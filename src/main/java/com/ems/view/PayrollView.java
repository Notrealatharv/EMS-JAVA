package com.ems.view;

import com.ems.model.*;
import com.ems.service.DataService;
import com.ems.utils.IdGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Payroll management view with monthly salary breakdown.
 * Shows base salary, allowances (HRA, bonus), deductions (tax, PF), and net salary.
 */
public class PayrollView {

    private final VBox view;
    private final DataService ds = DataService.getInstance();
    private TableView<PayrollRecord> table;
    private ObservableList<PayrollRecord> payrollData;
    private ComboBox<String> monthSelector;
    private Label totalLabel;

    public PayrollView() {
        view = new VBox(15);
        view.setPadding(new Insets(10));

        Label title = new Label("Salary & Payroll");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("View and manage monthly payroll for all employees");
        subtitle.getStyleClass().add("page-subtitle");

        // Toolbar
        HBox toolbar = buildToolbar();

        // Table
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        // Total row
        totalLabel = new Label("Total Payroll: ₹0");
        totalLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 0;");

        view.getChildren().addAll(title, subtitle, toolbar, table, totalLabel);
    }

    private HBox buildToolbar() {
        Label monthLabel = new Label("Month: ");
        monthLabel.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 14px;");

        // Generate last 12 months for selection
        monthSelector = new ComboBox<>();
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            YearMonth m = now.minusMonths(i);
            monthSelector.getItems().add(m.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        }
        monthSelector.setValue(now.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        monthSelector.setOnAction(e -> loadPayrollForSelectedMonth());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button generateBtn = new Button("⚡ Generate Payroll");
        generateBtn.getStyleClass().add("button-primary");
        generateBtn.setOnAction(e -> generatePayroll());

        Button editBtn = new Button("✏ Edit Salary");
        editBtn.getStyleClass().add("button-secondary");
        editBtn.setOnAction(e -> editSelectedPayroll());

        HBox toolbar = new HBox(12, monthLabel, monthSelector, spacer, generateBtn, editBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        return toolbar;
    }

    @SuppressWarnings("unchecked")
    private TableView<PayrollRecord> buildTable() {
        TableView<PayrollRecord> tv = new TableView<>();
        tv.setPlaceholder(new Label("No payroll records for this month"));

        TableColumn<PayrollRecord, String> empIdCol = new TableColumn<>("Emp ID");
        empIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmployeeId()));
        empIdCol.setPrefWidth(80);

        TableColumn<PayrollRecord, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> {
            Employee emp = ds.getEmployeeById(c.getValue().getEmployeeId());
            return new SimpleStringProperty(emp != null ? emp.getFullName() : "Unknown");
        });
        nameCol.setPrefWidth(150);

        TableColumn<PayrollRecord, String> baseCol = new TableColumn<>("Base");
        baseCol.setCellValueFactory(c -> new SimpleStringProperty(fmt(c.getValue().getBaseSalary())));
        baseCol.setPrefWidth(90);

        TableColumn<PayrollRecord, String> hraCol = new TableColumn<>("HRA");
        hraCol.setCellValueFactory(c -> new SimpleStringProperty(fmt(c.getValue().getHra())));
        hraCol.setPrefWidth(80);

        TableColumn<PayrollRecord, String> bonusCol = new TableColumn<>("Bonus");
        bonusCol.setCellValueFactory(c -> new SimpleStringProperty(fmt(c.getValue().getBonus())));
        bonusCol.setPrefWidth(80);

        TableColumn<PayrollRecord, String> taxCol = new TableColumn<>("Tax");
        taxCol.setCellValueFactory(c -> new SimpleStringProperty(fmt(c.getValue().getTax())));
        taxCol.setPrefWidth(80);

        TableColumn<PayrollRecord, String> pfCol = new TableColumn<>("PF");
        pfCol.setCellValueFactory(c -> new SimpleStringProperty(fmt(c.getValue().getProvidentFund())));
        pfCol.setPrefWidth(80);

        TableColumn<PayrollRecord, String> netCol = new TableColumn<>("Net Salary");
        netCol.setCellValueFactory(c -> new SimpleStringProperty(fmt(c.getValue().getNetSalary())));
        netCol.setPrefWidth(110);
        netCol.setStyle("-fx-font-weight: bold;");

        tv.getColumns().addAll(empIdCol, nameCol, baseCol, hraCol, bonusCol, taxCol, pfCol, netCol);

        payrollData = FXCollections.observableArrayList();
        tv.setItems(payrollData);
        return tv;
    }

    private String fmt(double val) {
        return String.format("₹%,.0f", val);
    }

    private YearMonth getSelectedMonth() {
        int idx = monthSelector.getSelectionModel().getSelectedIndex();
        return YearMonth.now().minusMonths(idx);
    }

    private void loadPayrollForSelectedMonth() {
        YearMonth month = getSelectedMonth();
        List<PayrollRecord> records = ds.getPayrollByMonth(month);
        payrollData.setAll(records);
        double total = records.stream().mapToDouble(PayrollRecord::getNetSalary).sum();
        totalLabel.setText(String.format("Total Payroll: ₹%,.0f", total));
    }

    /**
     * Generate payroll for all employees for the selected month
     * if not already generated.
     */
    private void generatePayroll() {
        YearMonth month = getSelectedMonth();
        List<Employee> employees = ds.getAllEmployees();
        int generated = 0;
        for (Employee emp : employees) {
            if (ds.getPayrollForEmployeeMonth(emp.getEmployeeId(), month) == null) {
                PayrollRecord pr = new PayrollRecord(IdGenerator.generatePayrollId(),
                        emp.getEmployeeId(), month, emp.getBaseSalary());
                pr.setProcessed(true);
                ds.addPayrollRecord(pr);
                generated++;
            }
        }
        loadPayrollForSelectedMonth();
        if (generated > 0) {
            com.ems.utils.ValidationUtils.showInfo("Payroll Generated",
                    generated + " payroll records generated for " + month.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        } else {
            com.ems.utils.ValidationUtils.showInfo("Already Generated",
                    "Payroll for this month already exists for all employees.");
        }
    }

    /**
     * Edit the selected payroll record (bonus, deductions, etc.).
     */
    private void editSelectedPayroll() {
        PayrollRecord sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            com.ems.utils.ValidationUtils.showWarning("No Selection", "Select a payroll record to edit.");
            return;
        }

        Dialog<PayrollRecord> dialog = new Dialog<>();
        dialog.setTitle("Edit Payroll");
        Employee emp = ds.getEmployeeById(sel.getEmployeeId());
        dialog.setHeaderText("Editing payroll for " + (emp != null ? emp.getFullName() : sel.getEmployeeId()));

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField baseField = new TextField(String.valueOf(sel.getBaseSalary()));
        TextField hraField = new TextField(String.valueOf(sel.getHra()));
        TextField bonusField = new TextField(String.valueOf(sel.getBonus()));
        TextField taxField = new TextField(String.valueOf(sel.getTax()));
        TextField pfField = new TextField(String.valueOf(sel.getProvidentFund()));

        grid.add(new Label("Base Salary:"), 0, 0); grid.add(baseField, 1, 0);
        grid.add(new Label("HRA:"), 0, 1); grid.add(hraField, 1, 1);
        grid.add(new Label("Bonus:"), 0, 2); grid.add(bonusField, 1, 2);
        grid.add(new Label("Tax:"), 0, 3); grid.add(taxField, 1, 3);
        grid.add(new Label("Provident Fund:"), 0, 4); grid.add(pfField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveType) {
                try {
                    sel.setBaseSalary(Double.parseDouble(baseField.getText()));
                    sel.setHra(Double.parseDouble(hraField.getText()));
                    sel.setBonus(Double.parseDouble(bonusField.getText()));
                    sel.setTax(Double.parseDouble(taxField.getText()));
                    sel.setProvidentFund(Double.parseDouble(pfField.getText()));
                    sel.calculateNetSalary();
                    return sel;
                } catch (NumberFormatException ex) {
                    com.ems.utils.ValidationUtils.showError("Invalid Input", "Enter valid numbers.");
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(pr -> {
            ds.updatePayrollRecord(pr);
            loadPayrollForSelectedMonth();
        });
    }

    public void refresh() {
        loadPayrollForSelectedMonth();
    }

    public VBox getView() { return view; }
}
