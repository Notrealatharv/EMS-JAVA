package com.ems.service;

import com.ems.model.*;
import com.ems.utils.IdGenerator;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;

/**
 * Loads sample data into the DataService for testing purposes.
 * Creates departments, roles, employees, attendance, leaves, and payroll records.
 */
public class SampleDataLoader {

    public static void load(DataService ds) {
        // --- Departments ---
        Department hr = new Department(IdGenerator.generateDepartmentId(), "Human Resources",
                "Handles recruitment, employee relations, and company culture");
        Department it = new Department(IdGenerator.generateDepartmentId(), "Information Technology",
                "Software development, IT infrastructure, and technical support");
        Department finance = new Department(IdGenerator.generateDepartmentId(), "Finance",
                "Budgeting, accounting, payroll processing, and financial planning");
        Department marketing = new Department(IdGenerator.generateDepartmentId(), "Marketing",
                "Brand awareness, campaigns, and market research");
        Department operations = new Department(IdGenerator.generateDepartmentId(), "Operations",
                "Day-to-day business operations and logistics");

        for (Department d : Arrays.asList(hr, it, finance, marketing, operations)) {
            ds.addDepartment(d);
        }

        // --- Roles ---
        Role hrMgr = new Role(IdGenerator.generateRoleId(), "HR Manager", hr.getDepartmentId(), 85000, "Leads HR");
        Role recruiter = new Role(IdGenerator.generateRoleId(), "Recruiter", hr.getDepartmentId(), 55000, "Talent acquisition");
        Role techLead = new Role(IdGenerator.generateRoleId(), "Tech Lead", it.getDepartmentId(), 120000, "Leads technical teams");
        Role srDev = new Role(IdGenerator.generateRoleId(), "Senior Developer", it.getDepartmentId(), 95000, "Experienced developer");
        Role jrDev = new Role(IdGenerator.generateRoleId(), "Junior Developer", it.getDepartmentId(), 55000, "Entry-level developer");
        Role sysAdmin = new Role(IdGenerator.generateRoleId(), "System Administrator", it.getDepartmentId(), 70000, "IT infrastructure");
        Role finMgr = new Role(IdGenerator.generateRoleId(), "Finance Manager", finance.getDepartmentId(), 90000, "Financial operations");
        Role acct = new Role(IdGenerator.generateRoleId(), "Accountant", finance.getDepartmentId(), 60000, "Accounting tasks");
        Role mktMgr = new Role(IdGenerator.generateRoleId(), "Marketing Manager", marketing.getDepartmentId(), 80000, "Marketing strategy");
        Role writer = new Role(IdGenerator.generateRoleId(), "Content Writer", marketing.getDepartmentId(), 45000, "Marketing content");
        Role opsMgr = new Role(IdGenerator.generateRoleId(), "Operations Manager", operations.getDepartmentId(), 85000, "Manages operations");

        for (Role r : Arrays.asList(hrMgr, recruiter, techLead, srDev, jrDev, sysAdmin, finMgr, acct, mktMgr, writer, opsMgr)) {
            ds.addRole(r);
        }

        // --- Employees ---
        Employee[] emps = {
            new Employee(IdGenerator.generateEmployeeId(), "Rajesh Kumar", 35, "Male",
                    "9876543210", "rajesh.kumar@company.com", LocalDate.of(2020, 3, 15),
                    it.getDepartmentId(), techLead.getRoleId(), 120000),
            new Employee(IdGenerator.generateEmployeeId(), "Priya Sharma", 28, "Female",
                    "9876543211", "priya.sharma@company.com", LocalDate.of(2021, 7, 1),
                    it.getDepartmentId(), srDev.getRoleId(), 95000),
            new Employee(IdGenerator.generateEmployeeId(), "Amit Singh", 24, "Male",
                    "9876543212", "amit.singh@company.com", LocalDate.of(2023, 1, 10),
                    it.getDepartmentId(), jrDev.getRoleId(), 55000),
            new Employee(IdGenerator.generateEmployeeId(), "Sneha Patel", 32, "Female",
                    "9876543213", "sneha.patel@company.com", LocalDate.of(2019, 6, 20),
                    hr.getDepartmentId(), hrMgr.getRoleId(), 85000),
            new Employee(IdGenerator.generateEmployeeId(), "Vikram Desai", 30, "Male",
                    "9876543214", "vikram.desai@company.com", LocalDate.of(2022, 4, 5),
                    finance.getDepartmentId(), acct.getRoleId(), 60000),
            new Employee(IdGenerator.generateEmployeeId(), "Ananya Reddy", 27, "Female",
                    "9876543215", "ananya.reddy@company.com", LocalDate.of(2022, 9, 12),
                    marketing.getDepartmentId(), writer.getRoleId(), 45000),
            new Employee(IdGenerator.generateEmployeeId(), "Rohan Joshi", 40, "Male",
                    "9876543216", "rohan.joshi@company.com", LocalDate.of(2018, 1, 3),
                    operations.getDepartmentId(), opsMgr.getRoleId(), 85000),
            new Employee(IdGenerator.generateEmployeeId(), "Kavita Nair", 29, "Female",
                    "9876543217", "kavita.nair@company.com", LocalDate.of(2023, 3, 20),
                    it.getDepartmentId(), jrDev.getRoleId(), 55000),
            new Employee(IdGenerator.generateEmployeeId(), "Suresh Menon", 38, "Male",
                    "9876543218", "suresh.menon@company.com", LocalDate.of(2019, 11, 15),
                    finance.getDepartmentId(), finMgr.getRoleId(), 90000),
            new Employee(IdGenerator.generateEmployeeId(), "Deepika Iyer", 26, "Female",
                    "9876543219", "deepika.iyer@company.com", LocalDate.of(2024, 2, 1),
                    hr.getDepartmentId(), recruiter.getRoleId(), 55000),
        };
        for (Employee e : emps) ds.addEmployee(e);

        // --- Attendance (last 5 working days) ---
        LocalDate today = LocalDate.now();
        for (Employee emp : emps) {
            for (int i = 0; i < 5; i++) {
                LocalDate date = today.minusDays(i);
                Attendance.Status status;
                if (i == 0) {
                    status = (emp == emps[2] || emp == emps[5]) ? Attendance.Status.ABSENT : Attendance.Status.PRESENT;
                } else {
                    double r = Math.random();
                    status = r > 0.85 ? Attendance.Status.ABSENT : r > 0.75 ? Attendance.Status.HALF_DAY : Attendance.Status.PRESENT;
                }
                ds.addAttendance(new Attendance(IdGenerator.generateAttendanceId(), emp.getEmployeeId(), date, status));
            }
        }

        // --- Leave Requests ---
        LeaveRequest lv1 = new LeaveRequest(IdGenerator.generateLeaveId(), emps[2].getEmployeeId(),
                LeaveRequest.LeaveType.SICK, today, today, "Feeling unwell");
        lv1.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        ds.addLeaveRequest(lv1);

        LeaveRequest lv2 = new LeaveRequest(IdGenerator.generateLeaveId(), emps[5].getEmployeeId(),
                LeaveRequest.LeaveType.CASUAL, today, today.plusDays(1), "Personal work");
        lv2.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        ds.addLeaveRequest(lv2);

        LeaveRequest lv3 = new LeaveRequest(IdGenerator.generateLeaveId(), emps[1].getEmployeeId(),
                LeaveRequest.LeaveType.EARNED, today.plusDays(5), today.plusDays(10), "Family vacation");
        lv3.setStatus(LeaveRequest.LeaveStatus.PENDING);
        ds.addLeaveRequest(lv3);

        // --- Payroll for current month ---
        YearMonth currentMonth = YearMonth.now();
        for (Employee emp : emps) {
            PayrollRecord pr = new PayrollRecord(IdGenerator.generatePayrollId(),
                    emp.getEmployeeId(), currentMonth, emp.getBaseSalary());
            pr.setProcessed(true);
            ds.addPayrollRecord(pr);
        }
    }
}
