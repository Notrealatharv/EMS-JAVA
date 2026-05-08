package com.ems.view;

import com.ems.model.Department;
import com.ems.service.DataService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Dashboard view showing key statistics:
 * total employees, present today, departments count, and total payroll.
 */
public class DashboardView {

    private final VBox view;
    private final DataService ds = DataService.getInstance();
    private Label totalEmpLabel, presentLabel, deptLabel, payrollLabel;
    private VBox departmentList;

    public DashboardView() {
        view = new VBox(20);
        view.setPadding(new Insets(10));

        // Page header
        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Overview of your organization");
        subtitle.getStyleClass().add("page-subtitle");

        // Stats cards row
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        VBox empCard = createStatCard("👥", "0", "Total Employees");
        totalEmpLabel = (Label) ((VBox)empCard.getChildren().get(0)).getChildren().get(1);

        VBox presCard = createStatCard("✅", "0", "Present Today");
        presentLabel = (Label) ((VBox)presCard.getChildren().get(0)).getChildren().get(1);

        VBox deptCard = createStatCard("🏢", "0", "Departments");
        deptLabel = (Label) ((VBox)deptCard.getChildren().get(0)).getChildren().get(1);

        VBox payCard = createStatCard("💰", "₹0", "Monthly Payroll");
        payrollLabel = (Label) ((VBox)payCard.getChildren().get(0)).getChildren().get(1);

        statsRow.getChildren().addAll(empCard, presCard, deptCard, payCard);

        // Department breakdown
        Label sectionTitle = new Label("Department Overview");
        sectionTitle.getStyleClass().add("section-title");

        departmentList = new VBox(10);
        departmentList.setPadding(new Insets(10, 0, 0, 0));

        view.getChildren().addAll(title, subtitle, statsRow, sectionTitle, departmentList);
        refresh();
    }

    /**
     * Create a styled statistics card with icon, value, and label.
     */
    private VBox createStatCard(String icon, String value, String label) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("stat-card-icon");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-card-value");

        Label textLabel = new Label(label);
        textLabel.getStyleClass().add("stat-card-label");

        VBox content = new VBox(5, iconLabel, valueLabel, textLabel);
        content.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(content);
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    /**
     * Refresh all dashboard statistics from the data service.
     */
    public void refresh() {
        int totalEmps = ds.getAllEmployees().size();
        long presentToday = ds.getPresentTodayCount();
        int totalDepts = ds.getAllDepartments().size();
        double totalPayroll = ds.getTotalPayrollForMonth(YearMonth.now());

        totalEmpLabel.setText(String.valueOf(totalEmps));
        presentLabel.setText(String.valueOf(presentToday));
        deptLabel.setText(String.valueOf(totalDepts));
        payrollLabel.setText(String.format("₹%,.0f", totalPayroll));

        // Refresh department breakdown
        departmentList.getChildren().clear();
        HBox deptRow = new HBox(15);
        deptRow.setAlignment(Pos.CENTER_LEFT);

        for (Department dept : ds.getAllDepartments()) {
            long count = ds.getEmployeeCountByDepartment(dept.getDepartmentId());

            Label nameLabel = new Label(dept.getName());
            nameLabel.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 14px; -fx-font-weight: bold;");

            Label countLabel = new Label(count + " employees");
            countLabel.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 12px;");

            VBox deptItem = new VBox(5, nameLabel, countLabel);
            deptItem.getStyleClass().add("stat-card");
            deptItem.setMinWidth(180);
            HBox.setHgrow(deptItem, Priority.ALWAYS);

            deptRow.getChildren().add(deptItem);
        }

        departmentList.getChildren().add(deptRow);
    }

    public VBox getView() {
        return view;
    }
}
