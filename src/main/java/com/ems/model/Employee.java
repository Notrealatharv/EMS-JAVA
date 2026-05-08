package com.ems.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Employee model class representing an employee record in the system.
 * Contains all personal and professional details of an employee.
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private String employeeId;
    private String fullName;
    private int age;
    private String gender;
    private String phone;
    private String email;
    private LocalDate joiningDate;
    private String departmentId;
    private String roleId;
    private double baseSalary;
    private boolean active;

    // Default constructor
    public Employee() {
        this.active = true;
        this.joiningDate = LocalDate.now();
    }

    // Parameterized constructor for creating a complete employee record
    public Employee(String employeeId, String fullName, int age, String gender,
                    String phone, String email, LocalDate joiningDate,
                    String departmentId, String roleId, double baseSalary) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.joiningDate = joiningDate;
        this.departmentId = departmentId;
        this.roleId = roleId;
        this.baseSalary = baseSalary;
        this.active = true;
    }

    // --- Getters and Setters ---

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }

    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return fullName + " (" + employeeId + ")";
    }
}
