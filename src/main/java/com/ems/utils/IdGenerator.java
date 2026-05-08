package com.ems.utils;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Utility class for generating unique IDs for all entities.
 * Uses atomic counters to ensure thread-safe ID generation.
 */
public class IdGenerator {

    private static final AtomicInteger employeeCounter = new AtomicInteger(1000);
    private static final AtomicInteger departmentCounter = new AtomicInteger(100);
    private static final AtomicInteger roleCounter = new AtomicInteger(200);
    private static final AtomicInteger attendanceCounter = new AtomicInteger(5000);
    private static final AtomicInteger leaveCounter = new AtomicInteger(3000);
    private static final AtomicInteger payrollCounter = new AtomicInteger(7000);

    /** Generate a unique Employee ID in format EMP-1001, EMP-1002, etc. */
    public static String generateEmployeeId() {
        return "EMP-" + employeeCounter.incrementAndGet();
    }

    /** Generate a unique Department ID in format DEPT-101, DEPT-102, etc. */
    public static String generateDepartmentId() {
        return "DEPT-" + departmentCounter.incrementAndGet();
    }

    /** Generate a unique Role ID in format ROLE-201, ROLE-202, etc. */
    public static String generateRoleId() {
        return "ROLE-" + roleCounter.incrementAndGet();
    }

    /** Generate a unique Attendance ID */
    public static String generateAttendanceId() {
        return "ATT-" + attendanceCounter.incrementAndGet();
    }

    /** Generate a unique Leave Request ID */
    public static String generateLeaveId() {
        return "LV-" + leaveCounter.incrementAndGet();
    }

    /** Generate a unique Payroll Record ID */
    public static String generatePayrollId() {
        return "PAY-" + payrollCounter.incrementAndGet();
    }

    /**
     * Initialize counters from existing data to prevent ID collisions
     * when loading persisted data.
     */
    public static void initializeCounters(int empMax, int deptMax, int roleMax,
                                           int attMax, int leaveMax, int payMax) {
        if (empMax > 0) employeeCounter.set(empMax);
        if (deptMax > 0) departmentCounter.set(deptMax);
        if (roleMax > 0) roleCounter.set(roleMax);
        if (attMax > 0) attendanceCounter.set(attMax);
        if (leaveMax > 0) leaveCounter.set(leaveMax);
        if (payMax > 0) payrollCounter.set(payMax);
    }
}
