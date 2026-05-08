package com.ems.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Attendance model class representing a single day's attendance record.
 * Tracks whether an employee was present, absent, or on half-day.
 */
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Enum representing possible attendance statuses for a day.
     */
    public enum Status {
        PRESENT("Present"),
        ABSENT("Absent"),
        HALF_DAY("Half Day"),
        ON_LEAVE("On Leave");

        private final String displayName;

        Status(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }

        @Override
        public String toString() { return displayName; }
    }

    private String attendanceId;
    private String employeeId;
    private LocalDate date;
    private Status status;
    private String remarks;

    // Default constructor
    public Attendance() {
        this.date = LocalDate.now();
        this.status = Status.PRESENT;
    }

    // Parameterized constructor
    public Attendance(String attendanceId, String employeeId, LocalDate date, Status status) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.date = date;
        this.status = status;
    }

    // --- Getters and Setters ---

    public String getAttendanceId() { return attendanceId; }
    public void setAttendanceId(String attendanceId) { this.attendanceId = attendanceId; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
