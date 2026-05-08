package com.ems.view;

import com.ems.model.Department;
import com.ems.model.Role;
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

/**
 * Department & Role management view.
 * Shows departments list and roles per department with CRUD operations.
 */
public class DepartmentView {

    private final VBox view;
    private final DataService ds = DataService.getInstance();
    private TableView<Department> deptTable;
    private TableView<Role> roleTable;
    private ObservableList<Department> deptData;
    private ObservableList<Role> roleData;

    public DepartmentView() {
        view = new VBox(15);
        view.setPadding(new Insets(10));

        Label title = new Label("Department & Role Management");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Create and manage departments and assign roles");
        subtitle.getStyleClass().add("page-subtitle");

        // Split: departments on left, roles on right
        HBox splitPane = new HBox(20);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        VBox deptSection = buildDepartmentSection();
        VBox roleSection = buildRoleSection();
        HBox.setHgrow(deptSection, Priority.ALWAYS);
        HBox.setHgrow(roleSection, Priority.ALWAYS);

        splitPane.getChildren().addAll(deptSection, roleSection);
        view.getChildren().addAll(title, subtitle, splitPane);
    }

    @SuppressWarnings("unchecked")
    private VBox buildDepartmentSection() {
        Label sectionTitle = new Label("Departments");
        sectionTitle.getStyleClass().add("section-title");

        Button addBtn = new Button("+ Add Department");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> showDepartmentForm(null));

        Button editBtn = new Button("✏ Edit");
        editBtn.getStyleClass().add("button-secondary");
        editBtn.setOnAction(e -> {
            Department sel = deptTable.getSelectionModel().getSelectedItem();
            if (sel != null) showDepartmentForm(sel);
        });

        Button delBtn = new Button("🗑 Delete");
        delBtn.getStyleClass().add("button-danger");
        delBtn.setOnAction(e -> {
            Department sel = deptTable.getSelectionModel().getSelectedItem();
            if (sel != null && ValidationUtils.showConfirmation("Delete Department",
                    "Delete " + sel.getName() + "? This won't remove linked employees.")) {
                ds.deleteDepartment(sel.getDepartmentId());
                refresh();
            }
        });

        HBox buttons = new HBox(8, addBtn, editBtn, delBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        deptTable = new TableView<>();
        deptTable.setPlaceholder(new Label("No departments"));

        TableColumn<Department, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartmentId()));
        idCol.setPrefWidth(90);

        TableColumn<Department, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(150);

        TableColumn<Department, String> countCol = new TableColumn<>("Employees");
        countCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(ds.getEmployeeCountByDepartment(c.getValue().getDepartmentId()))));
        countCol.setPrefWidth(80);

        TableColumn<Department, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        descCol.setPrefWidth(200);

        deptTable.getColumns().addAll(idCol, nameCol, countCol, descCol);
        deptData = FXCollections.observableArrayList(ds.getAllDepartments());
        deptTable.setItems(deptData);

        // When a department is selected, show its roles
        deptTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) loadRolesForDepartment(n.getDepartmentId());
            else roleData.clear();
        });

        VBox.setVgrow(deptTable, Priority.ALWAYS);
        VBox section = new VBox(10, sectionTitle, buttons, deptTable);
        return section;
    }

    @SuppressWarnings("unchecked")
    private VBox buildRoleSection() {
        Label sectionTitle = new Label("Roles / Designations");
        sectionTitle.getStyleClass().add("section-title");

        Button addBtn = new Button("+ Add Role");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> {
            Department sel = deptTable.getSelectionModel().getSelectedItem();
            if (sel != null) showRoleForm(null, sel.getDepartmentId());
            else ValidationUtils.showWarning("No Department", "Select a department first.");
        });

        Button delBtn = new Button("🗑 Delete");
        delBtn.getStyleClass().add("button-danger");
        delBtn.setOnAction(e -> {
            Role sel = roleTable.getSelectionModel().getSelectedItem();
            if (sel != null && ValidationUtils.showConfirmation("Delete Role", "Delete role " + sel.getTitle() + "?")) {
                ds.deleteRole(sel.getRoleId());
                Department dept = deptTable.getSelectionModel().getSelectedItem();
                if (dept != null) loadRolesForDepartment(dept.getDepartmentId());
            }
        });

        HBox buttons = new HBox(8, addBtn, delBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        roleTable = new TableView<>();
        roleTable.setPlaceholder(new Label("Select a department to view roles"));

        TableColumn<Role, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoleId()));
        idCol.setPrefWidth(90);

        TableColumn<Role, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setPrefWidth(160);

        TableColumn<Role, String> salaryCol = new TableColumn<>("Default Salary");
        salaryCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("₹%,.0f", c.getValue().getDefaultBaseSalary())));
        salaryCol.setPrefWidth(110);

        TableColumn<Role, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        descCol.setPrefWidth(180);

        roleTable.getColumns().addAll(idCol, titleCol, salaryCol, descCol);
        roleData = FXCollections.observableArrayList();
        roleTable.setItems(roleData);

        VBox.setVgrow(roleTable, Priority.ALWAYS);
        VBox section = new VBox(10, sectionTitle, buttons, roleTable);
        return section;
    }

    private void loadRolesForDepartment(String deptId) {
        roleData.setAll(ds.getRolesByDepartment(deptId));
    }

    private void showDepartmentForm(Department existing) {
        Dialog<Department> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Department" : "Edit Department");
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        nameField.setPromptText("Department Name");
        TextField descField = new TextField(existing != null ? existing.getDescription() : "");
        descField.setPromptText("Description");

        grid.add(new Label("Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Description:"), 0, 1); grid.add(descField, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(400);

        dialog.setResultConverter(btn -> {
            if (btn == saveType) {
                if (ValidationUtils.isEmpty(nameField.getText())) {
                    ValidationUtils.showError("Invalid", "Department name is required."); return null;
                }
                Department dept = existing != null ? existing : new Department();
                if (existing == null) dept.setDepartmentId(IdGenerator.generateDepartmentId());
                dept.setName(nameField.getText().trim());
                dept.setDescription(descField.getText().trim());
                return dept;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(dept -> {
            if (existing == null) ds.addDepartment(dept);
            else ds.updateDepartment(dept);
            refresh();
        });
    }

    private void showRoleForm(Role existing, String deptId) {
        Dialog<Role> dialog = new Dialog<>();
        dialog.setTitle("Add Role");
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Role Title");
        TextField salaryField = new TextField();
        salaryField.setPromptText("Default Base Salary");
        TextField descField = new TextField();
        descField.setPromptText("Description");

        grid.add(new Label("Title:"), 0, 0); grid.add(titleField, 1, 0);
        grid.add(new Label("Base Salary:"), 0, 1); grid.add(salaryField, 1, 1);
        grid.add(new Label("Description:"), 0, 2); grid.add(descField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveType) {
                if (ValidationUtils.isEmpty(titleField.getText())) {
                    ValidationUtils.showError("Invalid", "Role title is required."); return null;
                }
                double salary;
                try { salary = Double.parseDouble(salaryField.getText().trim()); } catch (Exception ex) {
                    ValidationUtils.showError("Invalid", "Enter a valid salary."); return null;
                }
                return new Role(IdGenerator.generateRoleId(), titleField.getText().trim(),
                        deptId, salary, descField.getText().trim());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(role -> {
            ds.addRole(role);
            loadRolesForDepartment(deptId);
        });
    }

    public void refresh() {
        deptData.setAll(ds.getAllDepartments());
        roleData.clear();
    }

    public VBox getView() { return view; }
}
