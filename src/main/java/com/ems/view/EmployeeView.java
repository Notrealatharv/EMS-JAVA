package com.ems.view;

import com.ems.model.*;
import com.ems.service.DataService;
import com.ems.utils.IdGenerator;
import com.ems.utils.ValidationUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Employee management view with TableView listing, search/filter,
 * and add/edit/delete functionality via form dialogs.
 */
public class EmployeeView {

    private final VBox view;
    private final DataService ds = DataService.getInstance();
    private TableView<Employee> table;
    private ObservableList<Employee> employeeData;
    private TextField searchField;

    public EmployeeView() {
        view = new VBox(15);
        view.setPadding(new Insets(10));

        // Header
        Label title = new Label("Employee Management");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Add, edit, search, and manage employee records");
        subtitle.getStyleClass().add("page-subtitle");

        // Toolbar: search + action buttons
        HBox toolbar = buildToolbar();

        // Table
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        view.getChildren().addAll(title, subtitle, toolbar, table);
    }

    private HBox buildToolbar() {
        searchField = new TextField();
        searchField.setPromptText("🔍 Search by name, department, or role...");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, o, n) -> filterEmployees(n));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Employee");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> showEmployeeForm(null));

        Button editBtn = new Button("✏ Edit");
        editBtn.getStyleClass().add("button-secondary");
        editBtn.setOnAction(e -> {
            Employee sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) showEmployeeForm(sel);
            else ValidationUtils.showWarning("No Selection", "Please select an employee to edit.");
        });

        Button delBtn = new Button("🗑 Delete");
        delBtn.getStyleClass().add("button-danger");
        delBtn.setOnAction(e -> deleteSelected());

        HBox toolbar = new HBox(12, searchField, spacer, addBtn, editBtn, delBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 5, 0));
        return toolbar;
    }

    @SuppressWarnings("unchecked")
    private TableView<Employee> buildTable() {
        TableView<Employee> tv = new TableView<>();
        tv.setPlaceholder(new Label("No employees found"));

        TableColumn<Employee, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmployeeId()));
        idCol.setPrefWidth(90);

        TableColumn<Employee, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameCol.setPrefWidth(160);

        TableColumn<Employee, String> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAge())));
        ageCol.setPrefWidth(50);

        TableColumn<Employee, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGender()));
        genderCol.setPrefWidth(70);

        TableColumn<Employee, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        phoneCol.setPrefWidth(110);

        TableColumn<Employee, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(180);

        TableColumn<Employee, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> {
            Department d = ds.getDepartmentById(c.getValue().getDepartmentId());
            return new SimpleStringProperty(d != null ? d.getName() : "N/A");
        });
        deptCol.setPrefWidth(130);

        TableColumn<Employee, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> {
            Role r = ds.getRoleById(c.getValue().getRoleId());
            return new SimpleStringProperty(r != null ? r.getTitle() : "N/A");
        });
        roleCol.setPrefWidth(130);

        TableColumn<Employee, String> salaryCol = new TableColumn<>("Base Salary");
        salaryCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("₹%,.0f", c.getValue().getBaseSalary())));
        salaryCol.setPrefWidth(100);

        tv.getColumns().addAll(idCol, nameCol, ageCol, genderCol, phoneCol, emailCol, deptCol, roleCol, salaryCol);

        employeeData = FXCollections.observableArrayList(ds.getAllEmployees());
        tv.setItems(employeeData);

        return tv;
    }

    private void filterEmployees(String query) {
        if (query == null || query.trim().isEmpty()) {
            employeeData.setAll(ds.getAllEmployees());
        } else {
            employeeData.setAll(ds.searchEmployees(query));
        }
    }

    private void deleteSelected() {
        Employee sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            ValidationUtils.showWarning("No Selection", "Please select an employee to delete.");
            return;
        }
        if (ValidationUtils.showConfirmation("Delete Employee",
                "Are you sure you want to delete " + sel.getFullName() + "?")) {
            ds.deleteEmployee(sel.getEmployeeId());
            refresh();
        }
    }

    /**
     * Show a dialog form for adding or editing an employee.
     */
    private void showEmployeeForm(Employee existing) {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add New Employee" : "Edit Employee");
        dialog.setHeaderText(existing == null ? "Enter employee details" : "Modify employee details");

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(existing != null ? existing.getFullName() : "");
        nameField.setPromptText("Full Name");
        TextField ageField = new TextField(existing != null ? String.valueOf(existing.getAge()) : "");
        ageField.setPromptText("Age");
        ComboBox<String> genderBox = new ComboBox<>(FXCollections.observableArrayList("Male", "Female", "Other"));
        if (existing != null) genderBox.setValue(existing.getGender());
        TextField phoneField = new TextField(existing != null ? existing.getPhone() : "");
        phoneField.setPromptText("Phone Number");
        TextField emailField = new TextField(existing != null ? existing.getEmail() : "");
        emailField.setPromptText("Email");
        DatePicker joinDatePicker = new DatePicker(existing != null ? existing.getJoiningDate() : LocalDate.now());

        ComboBox<Department> deptBox = new ComboBox<>(FXCollections.observableArrayList(ds.getAllDepartments()));
        ComboBox<Role> roleBox = new ComboBox<>();
        TextField salaryField = new TextField(existing != null ? String.valueOf(existing.getBaseSalary()) : "");
        salaryField.setPromptText("Base Salary");

        // When department changes, update roles dropdown
        deptBox.setOnAction(e -> {
            Department selDept = deptBox.getValue();
            if (selDept != null) {
                roleBox.setItems(FXCollections.observableArrayList(ds.getRolesByDepartment(selDept.getDepartmentId())));
            }
        });

        // Pre-select department and role for editing
        if (existing != null) {
            Department d = ds.getDepartmentById(existing.getDepartmentId());
            deptBox.setValue(d);
            if (d != null) {
                roleBox.setItems(FXCollections.observableArrayList(ds.getRolesByDepartment(d.getDepartmentId())));
                Role r = ds.getRoleById(existing.getRoleId());
                roleBox.setValue(r);
            }
        }

        // Layout the form
        grid.add(new Label("Full Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Age:"), 0, 1); grid.add(ageField, 1, 1);
        grid.add(new Label("Gender:"), 0, 2); grid.add(genderBox, 1, 2);
        grid.add(new Label("Phone:"), 0, 3); grid.add(phoneField, 1, 3);
        grid.add(new Label("Email:"), 0, 4); grid.add(emailField, 1, 4);
        grid.add(new Label("Joining Date:"), 0, 5); grid.add(joinDatePicker, 1, 5);
        grid.add(new Label("Department:"), 0, 6); grid.add(deptBox, 1, 6);
        grid.add(new Label("Role:"), 0, 7); grid.add(roleBox, 1, 7);
        grid.add(new Label("Base Salary:"), 0, 8); grid.add(salaryField, 1, 8);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(500);

        dialog.setResultConverter(btn -> {
            if (btn == saveType) {
                // Validate inputs
                String name = nameField.getText().trim();
                if (!ValidationUtils.isValidName(name)) {
                    ValidationUtils.showError("Invalid Name", "Name must be 2-50 letters."); return null;
                }
                int age;
                try { age = Integer.parseInt(ageField.getText().trim()); } catch (NumberFormatException ex) {
                    ValidationUtils.showError("Invalid Age", "Please enter a valid number."); return null;
                }
                if (!ValidationUtils.isValidAge(age)) {
                    ValidationUtils.showError("Invalid Age", "Age must be between 18 and 70."); return null;
                }
                if (genderBox.getValue() == null) {
                    ValidationUtils.showError("Missing Gender", "Please select a gender."); return null;
                }
                if (!ValidationUtils.isValidPhone(phoneField.getText())) {
                    ValidationUtils.showError("Invalid Phone", "Enter a 10-15 digit phone number."); return null;
                }
                if (!ValidationUtils.isValidEmail(emailField.getText())) {
                    ValidationUtils.showError("Invalid Email", "Enter a valid email address."); return null;
                }
                if (deptBox.getValue() == null || roleBox.getValue() == null) {
                    ValidationUtils.showError("Missing Fields", "Please select department and role."); return null;
                }
                double salary;
                try { salary = Double.parseDouble(salaryField.getText().trim()); } catch (NumberFormatException ex) {
                    ValidationUtils.showError("Invalid Salary", "Enter a valid salary amount."); return null;
                }

                Employee emp = existing != null ? existing : new Employee();
                if (existing == null) emp.setEmployeeId(IdGenerator.generateEmployeeId());
                emp.setFullName(name);
                emp.setAge(age);
                emp.setGender(genderBox.getValue());
                emp.setPhone(phoneField.getText().trim());
                emp.setEmail(emailField.getText().trim());
                emp.setJoiningDate(joinDatePicker.getValue());
                emp.setDepartmentId(deptBox.getValue().getDepartmentId());
                emp.setRoleId(roleBox.getValue().getRoleId());
                emp.setBaseSalary(salary);
                return emp;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(emp -> {
            if (existing == null) ds.addEmployee(emp);
            else ds.updateEmployee(emp);
            refresh();
        });
    }

    public void refresh() {
        employeeData.setAll(ds.getAllEmployees());
    }

    public VBox getView() { return view; }
}
