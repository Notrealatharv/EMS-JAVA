package com.ems.service;

import com.ems.model.*;
import com.ems.utils.DataPersistence;
import com.ems.utils.IdGenerator;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Central data service managing all in-memory data collections.
 * Singleton pattern — single source of truth for the application.
 */
public class DataService {

    private final List<Employee> employees = new ArrayList<>();
    private final List<Department> departments = new ArrayList<>();
    private final List<Role> roles = new ArrayList<>();
    private final List<Attendance> attendanceRecords = new ArrayList<>();
    private final List<LeaveRequest> leaveRequests = new ArrayList<>();
    private final List<PayrollRecord> payrollRecords = new ArrayList<>();

    private static final int MAX_SICK_LEAVE = 12;
    private static final int MAX_CASUAL_LEAVE = 12;
    private static final int MAX_EARNED_LEAVE = 15;

    private static DataService instance;

    private DataService() {}

    public static DataService getInstance() {
        if (instance == null) instance = new DataService();
        return instance;
    }

    // ======== INITIALIZATION ========

    public void loadData() {
        employees.addAll(DataPersistence.loadEmployees());
        departments.addAll(DataPersistence.loadDepartments());
        roles.addAll(DataPersistence.loadRoles());
        attendanceRecords.addAll(DataPersistence.loadAttendance());
        leaveRequests.addAll(DataPersistence.loadLeaveRequests());
        payrollRecords.addAll(DataPersistence.loadPayroll());
    }

    public void saveData() {
        DataPersistence.saveAll(employees, departments, roles,
                attendanceRecords, leaveRequests, payrollRecords);
    }

    public void loadSampleData() {
        if (!departments.isEmpty()) return;
        SampleDataLoader.load(this);
    }

    // ======== EMPLOYEE CRUD ========

    public void addEmployee(Employee e) { employees.add(e); }

    public void updateEmployee(Employee updated) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId().equals(updated.getEmployeeId())) {
                employees.set(i, updated); return;
            }
        }
    }

    public void deleteEmployee(String id) {
        employees.removeIf(e -> e.getEmployeeId().equals(id));
    }

    public List<Employee> getAllEmployees() { return new ArrayList<>(employees); }

    public Employee getEmployeeById(String id) {
        return employees.stream().filter(e -> e.getEmployeeId().equals(id)).findFirst().orElse(null);
    }

    public List<Employee> searchEmployees(String query) {
        String q = query.toLowerCase().trim();
        return employees.stream().filter(e -> {
            if (e.getFullName().toLowerCase().contains(q)) return true;
            Department d = getDepartmentById(e.getDepartmentId());
            if (d != null && d.getName().toLowerCase().contains(q)) return true;
            Role r = getRoleById(e.getRoleId());
            return r != null && r.getTitle().toLowerCase().contains(q);
        }).collect(Collectors.toList());
    }

    // ======== DEPARTMENT CRUD ========

    public void addDepartment(Department d) { departments.add(d); }

    public void updateDepartment(Department updated) {
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getDepartmentId().equals(updated.getDepartmentId())) {
                departments.set(i, updated); return;
            }
        }
    }

    public void deleteDepartment(String id) {
        departments.removeIf(d -> d.getDepartmentId().equals(id));
    }

    public List<Department> getAllDepartments() { return new ArrayList<>(departments); }

    public Department getDepartmentById(String id) {
        return departments.stream().filter(d -> d.getDepartmentId().equals(id)).findFirst().orElse(null);
    }

    public long getEmployeeCountByDepartment(String deptId) {
        return employees.stream().filter(e -> e.getDepartmentId().equals(deptId)).count();
    }

    // ======== ROLE CRUD ========

    public void addRole(Role r) { roles.add(r); }

    public void updateRole(Role updated) {
        for (int i = 0; i < roles.size(); i++) {
            if (roles.get(i).getRoleId().equals(updated.getRoleId())) {
                roles.set(i, updated); return;
            }
        }
    }

    public void deleteRole(String id) { roles.removeIf(r -> r.getRoleId().equals(id)); }

    public List<Role> getAllRoles() { return new ArrayList<>(roles); }

    public Role getRoleById(String id) {
        return roles.stream().filter(r -> r.getRoleId().equals(id)).findFirst().orElse(null);
    }

    public List<Role> getRolesByDepartment(String deptId) {
        return roles.stream().filter(r -> r.getDepartmentId().equals(deptId)).collect(Collectors.toList());
    }

    // ======== ATTENDANCE ========

    public void addAttendance(Attendance a) { attendanceRecords.add(a); }

    public List<Attendance> getAllAttendance() { return new ArrayList<>(attendanceRecords); }

    public List<Attendance> getAttendanceByEmployee(String empId) {
        return attendanceRecords.stream().filter(a -> a.getEmployeeId().equals(empId)).collect(Collectors.toList());
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceRecords.stream().filter(a -> a.getDate().equals(date)).collect(Collectors.toList());
    }

    public Attendance getAttendanceForEmployeeOnDate(String empId, LocalDate date) {
        return attendanceRecords.stream()
                .filter(a -> a.getEmployeeId().equals(empId) && a.getDate().equals(date))
                .findFirst().orElse(null);
    }

    public long getPresentTodayCount() {
        LocalDate today = LocalDate.now();
        return attendanceRecords.stream()
                .filter(a -> a.getDate().equals(today) && a.getStatus() == Attendance.Status.PRESENT)
                .count();
    }

    public Map<Attendance.Status, Long> getMonthlyAttendanceSummary(String empId, YearMonth month) {
        return attendanceRecords.stream()
                .filter(a -> a.getEmployeeId().equals(empId) && YearMonth.from(a.getDate()).equals(month))
                .collect(Collectors.groupingBy(Attendance::getStatus, Collectors.counting()));
    }

    // ======== LEAVE REQUESTS ========

    public void addLeaveRequest(LeaveRequest lr) { leaveRequests.add(lr); }

    public void updateLeaveRequest(LeaveRequest updated) {
        for (int i = 0; i < leaveRequests.size(); i++) {
            if (leaveRequests.get(i).getLeaveId().equals(updated.getLeaveId())) {
                leaveRequests.set(i, updated); return;
            }
        }
    }

    public List<LeaveRequest> getAllLeaveRequests() { return new ArrayList<>(leaveRequests); }

    public List<LeaveRequest> getLeaveRequestsByEmployee(String empId) {
        return leaveRequests.stream().filter(l -> l.getEmployeeId().equals(empId)).collect(Collectors.toList());
    }

    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveRequests.stream().filter(l -> l.getStatus() == LeaveRequest.LeaveStatus.PENDING).collect(Collectors.toList());
    }

    public Map<LeaveRequest.LeaveType, Integer> getLeaveBalance(String empId) {
        Map<LeaveRequest.LeaveType, Integer> balance = new HashMap<>();
        balance.put(LeaveRequest.LeaveType.SICK, MAX_SICK_LEAVE);
        balance.put(LeaveRequest.LeaveType.CASUAL, MAX_CASUAL_LEAVE);
        balance.put(LeaveRequest.LeaveType.EARNED, MAX_EARNED_LEAVE);
        int year = LocalDate.now().getYear();
        leaveRequests.stream()
                .filter(l -> l.getEmployeeId().equals(empId)
                        && l.getStatus() == LeaveRequest.LeaveStatus.APPROVED
                        && l.getStartDate().getYear() == year)
                .forEach(l -> balance.merge(l.getLeaveType(), -(int) l.getTotalDays(), Integer::sum));
        return balance;
    }

    // ======== PAYROLL ========

    public void addPayrollRecord(PayrollRecord p) { payrollRecords.add(p); }

    public void updatePayrollRecord(PayrollRecord updated) {
        for (int i = 0; i < payrollRecords.size(); i++) {
            if (payrollRecords.get(i).getPayrollId().equals(updated.getPayrollId())) {
                payrollRecords.set(i, updated); return;
            }
        }
    }

    public List<PayrollRecord> getAllPayrollRecords() { return new ArrayList<>(payrollRecords); }

    public List<PayrollRecord> getPayrollByEmployee(String empId) {
        return payrollRecords.stream().filter(p -> p.getEmployeeId().equals(empId)).collect(Collectors.toList());
    }

    public List<PayrollRecord> getPayrollByMonth(YearMonth month) {
        return payrollRecords.stream().filter(p -> p.getMonth().equals(month)).collect(Collectors.toList());
    }

    public PayrollRecord getPayrollForEmployeeMonth(String empId, YearMonth month) {
        return payrollRecords.stream()
                .filter(p -> p.getEmployeeId().equals(empId) && p.getMonth().equals(month))
                .findFirst().orElse(null);
    }

    public double getTotalPayrollForMonth(YearMonth month) {
        return payrollRecords.stream().filter(p -> p.getMonth().equals(month))
                .mapToDouble(PayrollRecord::getNetSalary).sum();
    }
}
