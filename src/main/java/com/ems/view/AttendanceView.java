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
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Attendance & Leave tracking view.
 * Tab 1: Mark daily attendance for all employees.
 * Tab 2: View/manage leave requests and balances.
 */
public class AttendanceView {

    private final VBox view;
    private final DataService ds = DataService.getInstance();
    private TableView<Employee> attTable;
    private TableView<LeaveRequest> leaveTable;
    private ObservableList<Employee> attData;
    private ObservableList<LeaveRequest> leaveData;
    private DatePicker datePicker;

    public AttendanceView() {
        view = new VBox(15);
        view.setPadding(new Insets(10));

        Label title = new Label("Attendance & Leave Tracking");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Mark daily attendance and manage leave requests");
        subtitle.getStyleClass().add("page-subtitle");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Tab attTab = new Tab("📅 Daily Attendance", buildAttendanceTab());
        Tab leaveTab = new Tab("🏖 Leave Requests", buildLeaveTab());
        tabs.getTabs().addAll(attTab, leaveTab);

        view.getChildren().addAll(title, subtitle, tabs);
    }

    // ======== ATTENDANCE TAB ========

    @SuppressWarnings("unchecked")
    private VBox buildAttendanceTab() {
        VBox pane = new VBox(12);
        pane.setPadding(new Insets(15));

        datePicker = new DatePicker(LocalDate.now());
        datePicker.setOnAction(e -> loadAttendanceForDate());

        Label dateLabel = new Label("Date: ");
        dateLabel.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 14px;");

        HBox toolbar = new HBox(10, dateLabel, datePicker);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        attTable = new TableView<>();
        attTable.setPlaceholder(new Label("No employees found"));

        TableColumn<Employee, String> idCol = new TableColumn<>("Emp ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmployeeId()));
        idCol.setPrefWidth(90);

        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameCol.setPrefWidth(180);

        TableColumn<Employee, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> {
            Department d = ds.getDepartmentById(c.getValue().getDepartmentId());
            return new SimpleStringProperty(d != null ? d.getName() : "N/A");
        });
        deptCol.setPrefWidth(130);

        TableColumn<Employee, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> {
            Attendance att = ds.getAttendanceForEmployeeOnDate(c.getValue().getEmployeeId(), datePicker.getValue());
            return new SimpleStringProperty(att != null ? att.getStatus().getDisplayName() : "Not Marked");
        });
        statusCol.setPrefWidth(100);

        // Action column with ComboBox for marking attendance
        TableColumn<Employee, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(160);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<Attendance.Status> combo = new ComboBox<>(
                    FXCollections.observableArrayList(Attendance.Status.values()));
            {
                combo.setOnAction(ev -> {
                    Employee emp = getTableView().getItems().get(getIndex());
                    markAttendance(emp, combo.getValue());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); }
                else {
                    Employee emp = getTableView().getItems().get(getIndex());
                    Attendance att = ds.getAttendanceForEmployeeOnDate(emp.getEmployeeId(), datePicker.getValue());
                    if (att != null) combo.setValue(att.getStatus());
                    else combo.setValue(null);
                    setGraphic(combo);
                }
            }
        });

        attTable.getColumns().addAll(idCol, nameCol, deptCol, statusCol, actionCol);
        attData = FXCollections.observableArrayList(ds.getAllEmployees());
        attTable.setItems(attData);

        VBox.setVgrow(attTable, Priority.ALWAYS);
        pane.getChildren().addAll(toolbar, attTable);
        return pane;
    }

    private void markAttendance(Employee emp, Attendance.Status status) {
        if (status == null) return;
        LocalDate date = datePicker.getValue();
        Attendance existing = ds.getAttendanceForEmployeeOnDate(emp.getEmployeeId(), date);
        if (existing != null) {
            existing.setStatus(status);
        } else {
            Attendance att = new Attendance(IdGenerator.generateAttendanceId(), emp.getEmployeeId(), date, status);
            ds.addAttendance(att);
        }
        // Refresh the table to show updated status
        attTable.refresh();
    }

    private void loadAttendanceForDate() {
        attTable.refresh();
    }

    // ======== LEAVE TAB ========

    @SuppressWarnings("unchecked")
    private VBox buildLeaveTab() {
        VBox pane = new VBox(12);
        pane.setPadding(new Insets(15));

        Button applyBtn = new Button("+ Apply Leave");
        applyBtn.getStyleClass().add("button-primary");
        applyBtn.setOnAction(e -> showLeaveForm());

        Button approveBtn = new Button("✅ Approve");
        approveBtn.getStyleClass().add("button-success");
        approveBtn.setOnAction(e -> updateLeaveStatus(LeaveRequest.LeaveStatus.APPROVED));

        Button rejectBtn = new Button("❌ Reject");
        rejectBtn.getStyleClass().add("button-danger");
        rejectBtn.setOnAction(e -> updateLeaveStatus(LeaveRequest.LeaveStatus.REJECTED));

        Button balanceBtn = new Button("📊 Check Balance");
        balanceBtn.getStyleClass().add("button-secondary");
        balanceBtn.setOnAction(e -> showLeaveBalance());

        HBox toolbar = new HBox(10, applyBtn, approveBtn, rejectBtn, balanceBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        leaveTable = new TableView<>();
        leaveTable.setPlaceholder(new Label("No leave requests"));

        TableColumn<LeaveRequest, String> idCol = new TableColumn<>("Leave ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLeaveId()));
        idCol.setPrefWidth(80);

        TableColumn<LeaveRequest, String> empCol = new TableColumn<>("Employee");
        empCol.setCellValueFactory(c -> {
            Employee emp = ds.getEmployeeById(c.getValue().getEmployeeId());
            return new SimpleStringProperty(emp != null ? emp.getFullName() : c.getValue().getEmployeeId());
        });
        empCol.setPrefWidth(150);

        TableColumn<LeaveRequest, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLeaveType().getDisplayName()));
        typeCol.setPrefWidth(100);

        TableColumn<LeaveRequest, String> fromCol = new TableColumn<>("From");
        fromCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartDate().toString()));
        fromCol.setPrefWidth(100);

        TableColumn<LeaveRequest, String> toCol = new TableColumn<>("To");
        toCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndDate().toString()));
        toCol.setPrefWidth(100);

        TableColumn<LeaveRequest, String> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotalDays())));
        daysCol.setPrefWidth(50);

        TableColumn<LeaveRequest, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReason()));
        reasonCol.setPrefWidth(160);

        TableColumn<LeaveRequest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        statusCol.setPrefWidth(90);

        leaveTable.getColumns().addAll(idCol, empCol, typeCol, fromCol, toCol, daysCol, reasonCol, statusCol);
        leaveData = FXCollections.observableArrayList(ds.getAllLeaveRequests());
        leaveTable.setItems(leaveData);

        VBox.setVgrow(leaveTable, Priority.ALWAYS);
        pane.getChildren().addAll(toolbar, leaveTable);
        return pane;
    }

    private void updateLeaveStatus(LeaveRequest.LeaveStatus newStatus) {
        LeaveRequest sel = leaveTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            ValidationUtils.showWarning("No Selection", "Select a leave request first.");
            return;
        }
        if (sel.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            ValidationUtils.showWarning("Already Processed", "This leave is already " + sel.getStatus().getDisplayName());
            return;
        }
        sel.setStatus(newStatus);
        ds.updateLeaveRequest(sel);
        leaveData.setAll(ds.getAllLeaveRequests());
        ValidationUtils.showInfo("Updated", "Leave request " + newStatus.getDisplayName().toLowerCase() + ".");
    }

    private void showLeaveForm() {
        Dialog<LeaveRequest> dialog = new Dialog<>();
        dialog.setTitle("Apply for Leave");
        ButtonType saveType = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        ComboBox<Employee> empBox = new ComboBox<>(FXCollections.observableArrayList(ds.getAllEmployees()));
        ComboBox<LeaveRequest.LeaveType> typeBox = new ComboBox<>(
                FXCollections.observableArrayList(LeaveRequest.LeaveType.values()));
        DatePicker fromPicker = new DatePicker(LocalDate.now());
        DatePicker toPicker = new DatePicker(LocalDate.now());
        TextField reasonField = new TextField();
        reasonField.setPromptText("Reason for leave");

        grid.add(new Label("Employee:"), 0, 0); grid.add(empBox, 1, 0);
        grid.add(new Label("Leave Type:"), 0, 1); grid.add(typeBox, 1, 1);
        grid.add(new Label("From:"), 0, 2); grid.add(fromPicker, 1, 2);
        grid.add(new Label("To:"), 0, 3); grid.add(toPicker, 1, 3);
        grid.add(new Label("Reason:"), 0, 4); grid.add(reasonField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(450);

        dialog.setResultConverter(btn -> {
            if (btn == saveType) {
                if (empBox.getValue() == null || typeBox.getValue() == null) {
                    ValidationUtils.showError("Missing Fields", "Select employee and leave type."); return null;
                }
                if (toPicker.getValue().isBefore(fromPicker.getValue())) {
                    ValidationUtils.showError("Invalid Dates", "End date must be after start date."); return null;
                }
                return new LeaveRequest(IdGenerator.generateLeaveId(),
                        empBox.getValue().getEmployeeId(), typeBox.getValue(),
                        fromPicker.getValue(), toPicker.getValue(), reasonField.getText().trim());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(lr -> {
            ds.addLeaveRequest(lr);
            leaveData.setAll(ds.getAllLeaveRequests());
        });
    }

    private void showLeaveBalance() {
        LeaveRequest sel = leaveTable.getSelectionModel().getSelectedItem();
        String empId;
        if (sel != null) {
            empId = sel.getEmployeeId();
        } else {
            // Let user pick an employee
            ChoiceDialog<Employee> picker = new ChoiceDialog<>(null, ds.getAllEmployees());
            picker.setTitle("Select Employee");
            picker.setHeaderText("Choose an employee to view leave balance:");
            var result = picker.showAndWait();
            if (result.isEmpty()) return;
            empId = result.get().getEmployeeId();
        }

        Employee emp = ds.getEmployeeById(empId);
        Map<LeaveRequest.LeaveType, Integer> balance = ds.getLeaveBalance(empId);

        String msg = String.format(
                "Sick Leave: %d days remaining\nCasual Leave: %d days remaining\nEarned Leave: %d days remaining",
                balance.getOrDefault(LeaveRequest.LeaveType.SICK, 0),
                balance.getOrDefault(LeaveRequest.LeaveType.CASUAL, 0),
                balance.getOrDefault(LeaveRequest.LeaveType.EARNED, 0)
        );
        ValidationUtils.showInfo("Leave Balance — " + (emp != null ? emp.getFullName() : empId), msg);
    }

    public void refresh() {
        attData.setAll(ds.getAllEmployees());
        leaveData.setAll(ds.getAllLeaveRequests());
        attTable.refresh();
    }

    public VBox getView() { return view; }
}
