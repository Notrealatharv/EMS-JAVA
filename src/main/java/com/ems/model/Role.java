package com.ems.model;

import java.io.Serializable;

/**
 * Role model class representing a job designation within a department.
 * Each role belongs to a specific department and has a default base salary.
 */
public class Role implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roleId;
    private String title;
    private String departmentId;
    private double defaultBaseSalary;
    private String description;

    // Default constructor
    public Role() {}

    // Parameterized constructor
    public Role(String roleId, String title, String departmentId, double defaultBaseSalary, String description) {
        this.roleId = roleId;
        this.title = title;
        this.departmentId = departmentId;
        this.defaultBaseSalary = defaultBaseSalary;
        this.description = description;
    }

    // --- Getters and Setters ---

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public double getDefaultBaseSalary() { return defaultBaseSalary; }
    public void setDefaultBaseSalary(double defaultBaseSalary) { this.defaultBaseSalary = defaultBaseSalary; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return title;
    }
}
