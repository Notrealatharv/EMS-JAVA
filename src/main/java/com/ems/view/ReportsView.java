package com.ems.view;

import com.ems.service.ExportService;
import com.ems.utils.ValidationUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Reports & Export view.
 * Allows users to generate and export reports in PDF and Excel formats.
 * Supports Employee List, Monthly Payroll, and Attendance Summary reports.
 */
public class ReportsView {

    private final VBox view;
    private final ExportService exportService = new ExportService();

    public ReportsView() {
        view = new VBox(20);
        view.setPadding(new Insets(10));

        Label title = new Label("Reports & Export");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Generate and export reports in PDF and Excel formats");
        subtitle.getStyleClass().add("page-subtitle");

        // Report cards
        HBox reportCards = new HBox(20);
        reportCards.setAlignment(Pos.CENTER_LEFT);

        VBox empReportCard = buildReportCard(
                "👥", "Employee List",
                "Complete list of all employees with details",
                "Export PDF", "Export Excel",
                this::exportEmployeePDF, this::exportEmployeeExcel
        );

        VBox payrollReportCard = buildPayrollReportCard();

        reportCards.getChildren().addAll(empReportCard, payrollReportCard);

        // Info section
        VBox infoBox = new VBox(10);
        infoBox.getStyleClass().add("card-panel");

        Label infoTitle = new Label("📋 Export Guide");
        infoTitle.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label info1 = new Label("• PDF reports are styled with headers, tables, and company branding");
        info1.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 13px;");
        Label info2 = new Label("• Excel reports include auto-sized columns and styled headers");
        info2.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 13px;");
        Label info3 = new Label("• Payroll reports include base salary, allowances, deductions, and net salary");
        info3.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 13px;");
        Label info4 = new Label("• All reports reflect the current data in the system");
        info4.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 13px;");

        infoBox.getChildren().addAll(infoTitle, info1, info2, info3, info4);

        view.getChildren().addAll(title, subtitle, reportCards, infoBox);
    }

    /**
     * Build a generic report card with icon, title, description, and two export buttons.
     */
    private VBox buildReportCard(String icon, String name, String desc,
                                  String btn1Text, String btn2Text,
                                  Runnable btn1Action, Runnable btn2Action) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-panel");
        card.setMinWidth(300);
        card.setMinHeight(200);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 36px;");

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label descLabel = new Label(desc);
        descLabel.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 12px;");
        descLabel.setWrapText(true);

        Button pdfBtn = new Button("📄 " + btn1Text);
        pdfBtn.getStyleClass().add("button-primary");
        pdfBtn.setOnAction(e -> btn1Action.run());

        Button excelBtn = new Button("📊 " + btn2Text);
        excelBtn.getStyleClass().add("button-success");
        excelBtn.setOnAction(e -> btn2Action.run());

        HBox buttons = new HBox(10, pdfBtn, excelBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(iconLabel, nameLabel, descLabel, buttons);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    /**
     * Build the payroll report card with a month selector.
     */
    private VBox buildPayrollReportCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-panel");
        card.setMinWidth(300);
        card.setMinHeight(200);

        Label iconLabel = new Label("💰");
        iconLabel.setStyle("-fx-font-size: 36px;");

        Label nameLabel = new Label("Monthly Payroll");
        nameLabel.setStyle("-fx-text-fill: #ccd6f6; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label descLabel = new Label("Detailed payroll breakdown for a selected month");
        descLabel.setStyle("-fx-text-fill: #8892b0; -fx-font-size: 12px;");
        descLabel.setWrapText(true);

        ComboBox<String> monthBox = new ComboBox<>();
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            monthBox.getItems().add(now.minusMonths(i).format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        }
        monthBox.setValue(now.format(DateTimeFormatter.ofPattern("MMMM yyyy")));

        Button pdfBtn = new Button("📄 Export PDF");
        pdfBtn.getStyleClass().add("button-primary");
        pdfBtn.setOnAction(e -> {
            int idx = monthBox.getSelectionModel().getSelectedIndex();
            YearMonth month = YearMonth.now().minusMonths(idx);
            exportPayrollPDF(month);
        });

        Button excelBtn = new Button("📊 Export Excel");
        excelBtn.getStyleClass().add("button-success");
        excelBtn.setOnAction(e -> {
            int idx = monthBox.getSelectionModel().getSelectedIndex();
            YearMonth month = YearMonth.now().minusMonths(idx);
            exportPayrollExcel(month);
        });

        HBox buttons = new HBox(10, pdfBtn, excelBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(iconLabel, nameLabel, descLabel, monthBox, buttons);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // ======== Export Actions ========

    private void exportEmployeePDF() {
        File file = showSaveDialog("Employee_List.pdf", "PDF files", "*.pdf");
        if (file != null) {
            try {
                exportService.exportEmployeeListPDF(file);
                ValidationUtils.showInfo("Export Successful", "Employee list exported to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                ValidationUtils.showError("Export Failed", ex.getMessage());
            }
        }
    }

    private void exportEmployeeExcel() {
        File file = showSaveDialog("Employee_List.xlsx", "Excel files", "*.xlsx");
        if (file != null) {
            try {
                exportService.exportEmployeeListExcel(file);
                ValidationUtils.showInfo("Export Successful", "Employee list exported to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                ValidationUtils.showError("Export Failed", ex.getMessage());
            }
        }
    }

    private void exportPayrollPDF(YearMonth month) {
        String filename = "Payroll_" + month.toString() + ".pdf";
        File file = showSaveDialog(filename, "PDF files", "*.pdf");
        if (file != null) {
            try {
                exportService.exportPayrollPDF(file, month);
                ValidationUtils.showInfo("Export Successful", "Payroll report exported to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                ValidationUtils.showError("Export Failed", ex.getMessage());
            }
        }
    }

    private void exportPayrollExcel(YearMonth month) {
        String filename = "Payroll_" + month.toString() + ".xlsx";
        File file = showSaveDialog(filename, "Excel files", "*.xlsx");
        if (file != null) {
            try {
                exportService.exportPayrollExcel(file, month);
                ValidationUtils.showInfo("Export Successful", "Payroll report exported to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                ValidationUtils.showError("Export Failed", ex.getMessage());
            }
        }
    }

    /**
     * Show a file save dialog and return the selected file.
     */
    private File showSaveDialog(String defaultName, String filterDesc, String filterExt) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Report");
        chooser.setInitialFileName(defaultName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterDesc, filterExt));
        // Get the current stage from the view's scene
        Stage stage = (Stage) view.getScene().getWindow();
        return chooser.showSaveDialog(stage);
    }

    public VBox getView() { return view; }
}
