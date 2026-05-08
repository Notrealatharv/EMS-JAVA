package com.ems.utils;

import com.ems.model.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Utility class for persisting and loading data to/from JSON files.
 * Uses Gson library with custom type adapters for Java 8 date types.
 */
public class DataPersistence {

    private static final String DATA_DIR = "data";
    private static final String EMPLOYEES_FILE = "employees.json";
    private static final String DEPARTMENTS_FILE = "departments.json";
    private static final String ROLES_FILE = "roles.json";
    private static final String ATTENDANCE_FILE = "attendance.json";
    private static final String LEAVE_FILE = "leave_requests.json";
    private static final String PAYROLL_FILE = "payroll.json";

    private static final Gson gson = createGson();

    /**
     * Create a Gson instance with custom serializers for LocalDate and YearMonth.
     */
    private static Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(YearMonth.class, new YearMonthAdapter())
                .create();
    }

    /** Ensure the data directory exists */
    private static void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    // --- Save Methods ---

    public static void saveEmployees(List<Employee> employees) {
        saveToFile(EMPLOYEES_FILE, employees);
    }

    public static void saveDepartments(List<Department> departments) {
        saveToFile(DEPARTMENTS_FILE, departments);
    }

    public static void saveRoles(List<Role> roles) {
        saveToFile(ROLES_FILE, roles);
    }

    public static void saveAttendance(List<Attendance> records) {
        saveToFile(ATTENDANCE_FILE, records);
    }

    public static void saveLeaveRequests(List<LeaveRequest> requests) {
        saveToFile(LEAVE_FILE, requests);
    }

    public static void savePayroll(List<PayrollRecord> records) {
        saveToFile(PAYROLL_FILE, records);
    }

    // --- Load Methods ---

    public static List<Employee> loadEmployees() {
        Type listType = new TypeToken<ArrayList<Employee>>() {}.getType();
        List<Employee> result = loadFromFile(EMPLOYEES_FILE, listType);
        return result != null ? result : new ArrayList<>();
    }

    public static List<Department> loadDepartments() {
        Type listType = new TypeToken<ArrayList<Department>>() {}.getType();
        List<Department> result = loadFromFile(DEPARTMENTS_FILE, listType);
        return result != null ? result : new ArrayList<>();
    }

    public static List<Role> loadRoles() {
        Type listType = new TypeToken<ArrayList<Role>>() {}.getType();
        List<Role> result = loadFromFile(ROLES_FILE, listType);
        return result != null ? result : new ArrayList<>();
    }

    public static List<Attendance> loadAttendance() {
        Type listType = new TypeToken<ArrayList<Attendance>>() {}.getType();
        List<Attendance> result = loadFromFile(ATTENDANCE_FILE, listType);
        return result != null ? result : new ArrayList<>();
    }

    public static List<LeaveRequest> loadLeaveRequests() {
        Type listType = new TypeToken<ArrayList<LeaveRequest>>() {}.getType();
        List<LeaveRequest> result = loadFromFile(LEAVE_FILE, listType);
        return result != null ? result : new ArrayList<>();
    }

    public static List<PayrollRecord> loadPayroll() {
        Type listType = new TypeToken<ArrayList<PayrollRecord>>() {}.getType();
        List<PayrollRecord> result = loadFromFile(PAYROLL_FILE, listType);
        return result != null ? result : new ArrayList<>();
    }

    // --- Generic File I/O ---

    private static <T> void saveToFile(String filename, T data) {
        ensureDataDir();
        try (Writer writer = new FileWriter(Paths.get(DATA_DIR, filename).toString())) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            System.err.println("Error saving to " + filename + ": " + e.getMessage());
        }
    }

    private static <T> T loadFromFile(String filename, Type type) {
        Path filePath = Paths.get(DATA_DIR, filename);
        if (!Files.exists(filePath)) {
            return null;
        }
        try (Reader reader = new FileReader(filePath.toString())) {
            return gson.fromJson(reader, type);
        } catch (IOException | JsonSyntaxException e) {
            System.err.println("Error loading from " + filename + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Save all data at once (called on application shutdown).
     */
    public static void saveAll(List<Employee> employees, List<Department> departments,
                               List<Role> roles, List<Attendance> attendance,
                               List<LeaveRequest> leaves, List<PayrollRecord> payroll) {
        saveEmployees(employees);
        saveDepartments(departments);
        saveRoles(roles);
        saveAttendance(attendance);
        saveLeaveRequests(leaves);
        savePayroll(payroll);
    }

    // --- Custom Type Adapters for Java 8 Date Types ---

    /**
     * Gson adapter for LocalDate serialization/deserialization.
     */
    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        @Override
        public JsonElement serialize(LocalDate date, Type type, JsonSerializationContext context) {
            return new JsonPrimitive(date.format(formatter));
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type type, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDate.parse(json.getAsString(), formatter);
        }
    }

    /**
     * Gson adapter for YearMonth serialization/deserialization.
     */
    private static class YearMonthAdapter implements JsonSerializer<YearMonth>, JsonDeserializer<YearMonth> {
        @Override
        public JsonElement serialize(YearMonth yearMonth, Type type, JsonSerializationContext context) {
            return new JsonPrimitive(yearMonth.toString());
        }

        @Override
        public YearMonth deserialize(JsonElement json, Type type, JsonDeserializationContext context)
                throws JsonParseException {
            return YearMonth.parse(json.getAsString());
        }
    }
}
