package com.ems.model;

import java.io.Serializable;
import java.time.YearMonth;

/**
 * PayrollRecord model class representing a single month's salary record.
 * Includes base salary, deductions, allowances, and net pay calculation.
 */
public class PayrollRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String payrollId;
    private String employeeId;
    private YearMonth month;
    private double baseSalary;

    // Allowances
    private double hra;        // House Rent Allowance
    private double bonus;      // Monthly bonus
    private double otherAllowances;

    // Deductions
    private double tax;        // Income tax deduction
    private double providentFund; // Provident Fund deduction
    private double otherDeductions;

    private double netSalary;
    private boolean processed;

    // Default constructor
    public PayrollRecord() {
        this.processed = false;
    }

    // Parameterized constructor
    public PayrollRecord(String payrollId, String employeeId, YearMonth month, double baseSalary) {
        this.payrollId = payrollId;
        this.employeeId = employeeId;
        this.month = month;
        this.baseSalary = baseSalary;
        this.processed = false;

        // Calculate default allowances and deductions based on base salary
        calculateDefaultValues();
    }

    /**
     * Calculate default allowances and deductions based on base salary.
     * HRA = 20% of base, Tax = 10%, PF = 12%
     */
    public void calculateDefaultValues() {
        this.hra = baseSalary * 0.20;
        this.bonus = 0;
        this.otherAllowances = 0;
        this.tax = baseSalary * 0.10;
        this.providentFund = baseSalary * 0.12;
        this.otherDeductions = 0;
        calculateNetSalary();
    }

    /**
     * Calculate net salary from base + allowances - deductions.
     */
    public void calculateNetSalary() {
        double totalAllowances = hra + bonus + otherAllowances;
        double totalDeductions = tax + providentFund + otherDeductions;
        this.netSalary = baseSalary + totalAllowances - totalDeductions;
    }

    /**
     * Get total allowances amount.
     */
    public double getTotalAllowances() {
        return hra + bonus + otherAllowances;
    }

    /**
     * Get total deductions amount.
     */
    public double getTotalDeductions() {
        return tax + providentFund + otherDeductions;
    }

    // --- Getters and Setters ---

    public String getPayrollId() { return payrollId; }
    public void setPayrollId(String payrollId) { this.payrollId = payrollId; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public YearMonth getMonth() { return month; }
    public void setMonth(YearMonth month) { this.month = month; }

    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
        calculateDefaultValues();
    }

    public double getHra() { return hra; }
    public void setHra(double hra) {
        this.hra = hra;
        calculateNetSalary();
    }

    public double getBonus() { return bonus; }
    public void setBonus(double bonus) {
        this.bonus = bonus;
        calculateNetSalary();
    }

    public double getOtherAllowances() { return otherAllowances; }
    public void setOtherAllowances(double otherAllowances) {
        this.otherAllowances = otherAllowances;
        calculateNetSalary();
    }

    public double getTax() { return tax; }
    public void setTax(double tax) {
        this.tax = tax;
        calculateNetSalary();
    }

    public double getProvidentFund() { return providentFund; }
    public void setProvidentFund(double providentFund) {
        this.providentFund = providentFund;
        calculateNetSalary();
    }

    public double getOtherDeductions() { return otherDeductions; }
    public void setOtherDeductions(double otherDeductions) {
        this.otherDeductions = otherDeductions;
        calculateNetSalary();
    }

    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }

    public boolean isProcessed() { return processed; }
    public void setProcessed(boolean processed) { this.processed = processed; }
}
