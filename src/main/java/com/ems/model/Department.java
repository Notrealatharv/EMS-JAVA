package com.ems.model;

import java.io.Serializable;

/**
 * Department model class representing an organizational department.
 * Departments group employees and contain multiple roles.
 */
public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String departmentId;
    private String name;
    private String description;
    private String headEmployeeId; // Employee ID of the department head

    // Default constructor
    public Department() {}

    // Parameterized constructor
    public Department(String departmentId, String name, String description) {
        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
    }

    // --- Getters and Setters ---

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getHeadEmployeeId() { return headEmployeeId; }
    public void setHeadEmployeeId(String headEmployeeId) { this.headEmployeeId = headEmployeeId; }

    @Override
    public String toString() {
        return name;
    }
}
