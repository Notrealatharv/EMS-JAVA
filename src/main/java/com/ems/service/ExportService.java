package com.ems.service;

import com.ems.model.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for exporting reports to PDF (iTextPDF) and Excel (Apache POI).
 * Supports employee list, payroll summary, and attendance reports.
 */
public class ExportService {

    private final DataService dataService = DataService.getInstance();

    // ======== PDF EXPORT ========

    /**
     * Export employee list to PDF file.
     */
    public void exportEmployeeListPDF(File file) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();

        // Title
        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD,
                new BaseColor(44, 62, 80));
        Paragraph title = new Paragraph("Employee List Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        doc.add(title);

        // Date
        com.itextpdf.text.Font dateFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.NORMAL,
                BaseColor.GRAY);
        Paragraph date = new Paragraph("Generated: " + java.time.LocalDate.now().toString(), dateFont);
        date.setAlignment(Element.ALIGN_RIGHT);
        date.setSpacingAfter(15);
        doc.add(date);

        // Table
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.2f, 2f, 0.8f, 1.5f, 1.5f, 1.5f, 1.5f});

        // Header
        String[] headers = {"Emp ID", "Name", "Age", "Department", "Role", "Email", "Joining Date"};
        com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 9, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(new BaseColor(52, 73, 94));
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // Data rows
        com.itextpdf.text.Font cellFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 8);
        List<Employee> employees = dataService.getAllEmployees();
        boolean alt = false;
        for (Employee emp : employees) {
            BaseColor bg = alt ? new BaseColor(236, 240, 241) : BaseColor.WHITE;
            Department dept = dataService.getDepartmentById(emp.getDepartmentId());
            Role role = dataService.getRoleById(emp.getRoleId());

            addCell(table, emp.getEmployeeId(), cellFont, bg);
            addCell(table, emp.getFullName(), cellFont, bg);
            addCell(table, String.valueOf(emp.getAge()), cellFont, bg);
            addCell(table, dept != null ? dept.getName() : "N/A", cellFont, bg);
            addCell(table, role != null ? role.getTitle() : "N/A", cellFont, bg);
            addCell(table, emp.getEmail(), cellFont, bg);
            addCell(table, emp.getJoiningDate().toString(), cellFont, bg);
            alt = !alt;
        }

        doc.add(table);
        doc.close();
    }

    /**
     * Export monthly payroll to PDF.
     */
    public void exportPayrollPDF(File file, YearMonth month) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();

        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD,
                new BaseColor(44, 62, 80));
        Paragraph title = new Paragraph("Payroll Report - " + month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        doc.add(title);

        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);

        String[] headers = {"Emp ID", "Name", "Base Salary", "HRA", "Bonus", "Tax", "PF", "Net Salary"};
        com.itextpdf.text.Font hFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 9, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, hFont));
            cell.setBackgroundColor(new BaseColor(39, 174, 96));
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        com.itextpdf.text.Font cFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 8);
        List<PayrollRecord> records = dataService.getPayrollByMonth(month);
        boolean alt = false;
        for (PayrollRecord pr : records) {
            BaseColor bg = alt ? new BaseColor(236, 240, 241) : BaseColor.WHITE;
            Employee emp = dataService.getEmployeeById(pr.getEmployeeId());
            String name = emp != null ? emp.getFullName() : "Unknown";

            addCell(table, pr.getEmployeeId(), cFont, bg);
            addCell(table, name, cFont, bg);
            addCell(table, String.format("₹%.0f", pr.getBaseSalary()), cFont, bg);
            addCell(table, String.format("₹%.0f", pr.getHra()), cFont, bg);
            addCell(table, String.format("₹%.0f", pr.getBonus()), cFont, bg);
            addCell(table, String.format("₹%.0f", pr.getTax()), cFont, bg);
            addCell(table, String.format("₹%.0f", pr.getProvidentFund()), cFont, bg);
            addCell(table, String.format("₹%.0f", pr.getNetSalary()), cFont, bg);
            alt = !alt;
        }

        doc.add(table);
        doc.close();
    }

    private void addCell(PdfPTable table, String text, com.itextpdf.text.Font font, BaseColor bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        table.addCell(cell);
    }

    // ======== EXCEL EXPORT ========

    /**
     * Export employee list to Excel (.xlsx).
     */
    public void exportEmployeeListExcel(File file) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Employees");

        // Header style
        CellStyle headerStyle = wb.createCellStyle();
        Font hf = wb.createFont();
        hf.setBold(true);
        hf.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(hf);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        String[] headers = {"Emp ID", "Name", "Age", "Gender", "Phone", "Email", "Department", "Role", "Joining Date", "Base Salary"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        List<Employee> employees = dataService.getAllEmployees();
        int rowNum = 1;
        for (Employee emp : employees) {
            Row row = sheet.createRow(rowNum++);
            Department dept = dataService.getDepartmentById(emp.getDepartmentId());
            Role role = dataService.getRoleById(emp.getRoleId());
            row.createCell(0).setCellValue(emp.getEmployeeId());
            row.createCell(1).setCellValue(emp.getFullName());
            row.createCell(2).setCellValue(emp.getAge());
            row.createCell(3).setCellValue(emp.getGender());
            row.createCell(4).setCellValue(emp.getPhone());
            row.createCell(5).setCellValue(emp.getEmail());
            row.createCell(6).setCellValue(dept != null ? dept.getName() : "N/A");
            row.createCell(7).setCellValue(role != null ? role.getTitle() : "N/A");
            row.createCell(8).setCellValue(emp.getJoiningDate().toString());
            row.createCell(9).setCellValue(emp.getBaseSalary());
        }

        for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            wb.write(fos);
        }
        wb.close();
    }

    /**
     * Export payroll to Excel (.xlsx).
     */
    public void exportPayrollExcel(File file, YearMonth month) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Payroll - " + month.toString());

        CellStyle headerStyle = wb.createCellStyle();
        Font hf = wb.createFont();
        hf.setBold(true);
        hf.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(hf);
        headerStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        String[] headers = {"Emp ID", "Name", "Base Salary", "HRA", "Bonus", "Other Allow.", "Tax", "PF", "Other Ded.", "Net Salary"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        List<PayrollRecord> records = dataService.getPayrollByMonth(month);
        int rowNum = 1;
        for (PayrollRecord pr : records) {
            Row row = sheet.createRow(rowNum++);
            Employee emp = dataService.getEmployeeById(pr.getEmployeeId());
            row.createCell(0).setCellValue(pr.getEmployeeId());
            row.createCell(1).setCellValue(emp != null ? emp.getFullName() : "Unknown");
            row.createCell(2).setCellValue(pr.getBaseSalary());
            row.createCell(3).setCellValue(pr.getHra());
            row.createCell(4).setCellValue(pr.getBonus());
            row.createCell(5).setCellValue(pr.getOtherAllowances());
            row.createCell(6).setCellValue(pr.getTax());
            row.createCell(7).setCellValue(pr.getProvidentFund());
            row.createCell(8).setCellValue(pr.getOtherDeductions());
            row.createCell(9).setCellValue(pr.getNetSalary());
        }

        for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            wb.write(fos);
        }
        wb.close();
    }
}
