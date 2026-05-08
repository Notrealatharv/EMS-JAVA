package com.ems.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;

/**
 * Main application view with sidebar navigation and content area.
 * Manages page switching between Dashboard, Employees, Departments, Payroll, Attendance, and Reports.
 */
public class MainView {

    private final BorderPane root;
    private final StackPane contentArea;
    private Button activeButton;

    // Page views
    private final DashboardView dashboardView;
    private final EmployeeView employeeView;
    private final DepartmentView departmentView;
    private final PayrollView payrollView;
    private final AttendanceView attendanceView;
    private final ReportsView reportsView;

    public MainView() {
        root = new BorderPane();

        // Initialize page views
        dashboardView = new DashboardView();
        employeeView = new EmployeeView();
        departmentView = new DepartmentView();
        payrollView = new PayrollView();
        attendanceView = new AttendanceView();
        reportsView = new ReportsView();

        // Build sidebar
        VBox sidebar = buildSidebar();
        sidebar.getStyleClass().add("sidebar");

        // Content area
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");

        root.setLeft(sidebar);
        root.setCenter(contentArea);

        // Show dashboard by default
        showPage(dashboardView.getView());
    }

    /**
     * Build the sidebar with navigation buttons.
     */
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setSpacing(0);

        // App branding
        Label title = new Label("⚡ EMS");
        title.getStyleClass().add("sidebar-title");

        Label subtitle = new Label("Employee Management");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox brandBox = new VBox(title, subtitle);
        brandBox.setPadding(new Insets(0, 0, 10, 0));

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #233554;");

        // Navigation buttons
        Button btnDashboard = createNavButton("📊  Dashboard");
        Button btnEmployees = createNavButton("👥  Employees");
        Button btnDepartments = createNavButton("🏢  Departments");
        Button btnPayroll = createNavButton("💰  Payroll");
        Button btnAttendance = createNavButton("📅  Attendance");
        Button btnReports = createNavButton("📄  Reports");

        // Set click handlers
        btnDashboard.setOnAction(e -> { setActive(btnDashboard); dashboardView.refresh(); showPage(dashboardView.getView()); });
        btnEmployees.setOnAction(e -> { setActive(btnEmployees); employeeView.refresh(); showPage(employeeView.getView()); });
        btnDepartments.setOnAction(e -> { setActive(btnDepartments); departmentView.refresh(); showPage(departmentView.getView()); });
        btnPayroll.setOnAction(e -> { setActive(btnPayroll); payrollView.refresh(); showPage(payrollView.getView()); });
        btnAttendance.setOnAction(e -> { setActive(btnAttendance); attendanceView.refresh(); showPage(attendanceView.getView()); });
        btnReports.setOnAction(e -> { setActive(btnReports); showPage(reportsView.getView()); });

        // Set Dashboard as initial active
        setActive(btnDashboard);

        // Bottom section
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label version = new Label("v1.0.0");
        version.setStyle("-fx-text-fill: #5a6a8a; -fx-font-size: 11px; -fx-padding: 10 20;");

        sidebar.getChildren().addAll(
                brandBox, sep,
                btnDashboard, btnEmployees, btnDepartments,
                btnPayroll, btnAttendance, btnReports,
                spacer, version
        );

        return sidebar;
    }

    /**
     * Create a styled navigation button.
     */
    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    /**
     * Set the active navigation button styling.
     */
    private void setActive(Button btn) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-button-active");
        }
        btn.getStyleClass().add("nav-button-active");
        activeButton = btn;
    }

    /**
     * Switch the content area to show the given page.
     */
    private void showPage(Region page) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(page);
    }

    public BorderPane getRoot() {
        return root;
    }
}
