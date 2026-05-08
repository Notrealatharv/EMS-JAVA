# 🏢 Employee Management System (EMS)

A comprehensive **JavaFX Desktop Application** for managing employees, departments, payroll, attendance, and leave tracking — built with modern MVC architecture.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-17-blue?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=flat-square&logo=apache-maven)

---

## ✨ Features

### 📊 Dashboard
- Real-time statistics: total employees, present today, departments, monthly payroll
- Department-wise employee breakdown

### 👥 Employee Management
- Add, edit, and delete employee records
- Auto-generated Employee IDs (EMP-1001, EMP-1002, ...)
- Fields: Name, Age, Gender, Phone, Email, Joining Date, Department, Role, Salary
- **Search & Filter** by name, department, or role (real-time)

### 🏢 Department & Role Management
- Create and manage departments (HR, IT, Finance, Marketing, Operations)
- Assign roles/designations within departments
- View employee count per department
- Split-pane view: departments ↔ linked roles

### 💰 Salary & Payroll
- Define base salary per employee
- Auto-calculate: HRA (20%), Tax (10%), PF (12%)
- Edit individual payroll records (bonus, deductions)
- Monthly payroll generation for all employees
- View total payroll cost per month

### 📅 Attendance & Leave Tracking
- **Daily Attendance**: Mark Present / Absent / Half-day per employee
- **Leave Requests**: Apply, approve, or reject leaves (Sick, Casual, Earned)
- **Leave Balance**: Track remaining leave days per employee per year

### 📄 Reports & Export
- **PDF Export** (iTextPDF): Styled employee list and payroll reports
- **Excel Export** (Apache POI): Auto-sized columns with formatted headers
- File chooser dialog for save location

---

## 🛠️ Tech Stack

| Component       | Technology                  |
|----------------|-----------------------------|
| Language        | Java 17                     |
| UI Framework    | JavaFX 17                   |
| Build Tool      | Maven                       |
| JSON Storage    | Gson 2.10.1                 |
| PDF Export      | iTextPDF 5.5.13.3           |
| Excel Export    | Apache POI 5.2.5            |
| Architecture    | MVC (Model-View-Controller) |

---

## 📁 Project Structure

```
src/main/java/com/ems/
├── Main.java                    # Application entry point
├── model/                       # Data models (POJO classes)
│   ├── Employee.java
│   ├── Department.java
│   ├── Role.java
│   ├── Attendance.java
│   ├── LeaveRequest.java
│   └── PayrollRecord.java
├── view/                        # JavaFX UI views
│   ├── MainView.java            # Sidebar navigation + page routing
│   ├── DashboardView.java       # Dashboard statistics
│   ├── EmployeeView.java        # Employee CRUD + search
│   ├── DepartmentView.java      # Department & Role management
│   ├── PayrollView.java         # Payroll management
│   ├── AttendanceView.java      # Attendance & Leave tracking
│   └── ReportsView.java         # Report export (PDF/Excel)
├── service/                     # Business logic layer
│   ├── DataService.java         # Central data management (Singleton)
│   ├── SampleDataLoader.java    # Pre-loaded test data
│   └── ExportService.java       # PDF & Excel export service
└── utils/                       # Utility classes
    ├── IdGenerator.java         # Auto-ID generation
    ├── ValidationUtils.java     # Input validation + dialogs
    └── DataPersistence.java     # JSON file I/O

src/main/resources/
└── styles/
    └── main.css                 # Modern dark theme stylesheet

data/                            # Auto-generated JSON data files
├── employees.json
├── departments.json
├── roles.json
├── attendance.json
├── leave_requests.json
└── payroll.json
```

---

## 🚀 Setup & Run

### Prerequisites
- **Java JDK 17+** installed ([Download](https://adoptium.net/))
- **Maven 3.8+** installed ([Download](https://maven.apache.org/download.cgi))

### Build & Run

```bash
# Clone or navigate to the project directory
cd javaproject

# Compile the project
mvn clean compile

# Run the application
mvn javafx:run
```

### Alternative: Package as JAR

```bash
mvn clean package
java --module-path <path-to-javafx-sdk>/lib --add-modules javafx.controls,javafx.fxml -jar target/employee-management-system-1.0.0.jar
```

---

## 📦 Sample Data

The application comes **pre-loaded with sample data** for immediate testing:

| Category     | Sample Data                                                |
|-------------|-------------------------------------------------------------|
| Departments  | HR, IT, Finance, Marketing, Operations (5)                 |
| Roles        | HR Manager, Tech Lead, Senior Dev, Junior Dev, etc. (11)   |
| Employees    | 10 employees across all departments                        |
| Attendance   | Last 5 days of attendance records                          |
| Leave        | 3 sample leave requests (Approved, Pending)                |
| Payroll      | Current month payroll for all 10 employees                 |

Data is automatically **saved to JSON files** on exit and **loaded on startup**.

---

## 🎨 UI Theme

Modern **dark theme** with:
- Navy blue & crimson red color scheme
- Sidebar navigation with active state highlighting
- Styled TableViews with alternating row colors
- Form validation with visual error indicators
- Responsive card-based dashboard layout

---

## 📝 License

This project is for educational purposes. Feel free to use and modify.
