# Online Complaint Management System

A professional, enterprise-grade Java desktop application designed to streamline, manage, and resolve customer grievances. Built with standard Swing components (incorporating a custom, anti-aliased dark-themed design system) and powered by a layered architecture (Controller/View -> Service -> Repository -> File Database), this application delivers an out-of-the-box solution for ticketing workflows and support operations.

---

## 1. Product Overview

The **Online Complaint Management System** is a client-server desktop platform developed to replace archaic manual grievance handling with automated ticket tracking, priority assessment, and staff resolution workflows. It addresses the inefficiencies of spreadsheets and paper forms by introducing a structured state machine that logs complaints, routes them to administrators, tracks real-time progress, and records customer satisfaction metrics upon closure.

---

## 2. Key Features

### 👤 Customer Experience
* **Secure Registration & Authentication**: User sign-ups are protected by SHA-256 password hashing.
* **Ticket Submission**: Lodge complaints with structured categories, priorities, and description contexts.
* **Real-time Status Tracking**: View submitted tickets inside a modern styled datagrid showing current status logs.
* **Closure & Satisfaction Audits**: Once an agent resolves a ticket, customers can close the ticket, leave a 1-to-5 star rating, and write qualitative feedback notes.

### 🛡️ Operations Control (Admin Panel)
* **Performance Metric Cards (KPIs)**: Dashboards displaying operational counters: Total, Open, Resolved, and Closed tickets.
* **Staff Assignment (Claim Tickets)**: Claims ticket handling and updates status to `ASSIGNED` and `IN_PROGRESS` in one click.
* **Dynamic Datagrid Filtering**: Instantly search/filter complaints in real-time by Status, Priority, or Category.
* **Resolution Engine**: Submit text resolutions which are logged with timestamps and audit-locked to the assigned admin.
* **Rejection Logs**: Reject duplicate or invalid complaints with mandatory reason codes.

### ⚙️ Engine & Architecture
* **Layered Architecture**: Decoupled package boundaries (`model`, `service`, `repository`, `utility`, `exception`, `ui`) ensure modularity and clean refactoring.
* **Disk Persistence**: Stores data securely in RFC-4180 compliant CSV files, fully handling nested commas, quotes, and line breaks without external parser libraries.
* **Custom UI Design System**: Tailored dark-mode components (`RoundedPanel`, `StyledButton`, `StyledTextField`, `StyledPasswordField`) with custom graphics anti-aliasing and rollover hover colors.

---

## 3. System Architecture & Lifecycle

### 📊 Class Dependencies & Layering

```
               [ com.enterprise.cms.ui ] (View Layer)
      (LoginFrame, CustomerDashboard, AdminDashboard, Theme)
                          │
                          ▼
            [ com.enterprise.cms.service ] (Business Logic)
             (UserService, ComplaintService)
                          │
                          ▼
         [ com.enterprise.cms.repository ] (Data Abstraction)
          (UserRepository, ComplaintRepository)
                          │
                          ▼
           [ com.enterprise.cms.utility ] (File Utilities)
                (FileManager, InputValidator)
                          │
                          ▼
             [ data/ ] (Persistent CSV Storage)
               (users.csv, complaints.csv)
```

### 🔄 Complaint State Machine (Ticket Lifecycle)

```
        [ CUSTOMER ]                    [ ADMINISTRATOR ]              [ CUSTOMER ]
       Lodge Complaint ──► [ OPEN ] ──► Assign Agent ──► [ ASSIGNED ] 
                                                                │
                                                                ▼
    [ CLOSED ] ◄── Rate Resolution ◄── [ RESOLVED ] ◄── Resolve ◄── [ IN_PROGRESS ]
        │                                  ▲
        ▼                                  │
    (Archived)                      [ REJECTED ] (If ticket invalid/duplicate)
```

---

## 4. Folder Structure

```
Online-Complaint-Management-System/
├── src/
│   └── com/
│       └── enterprise/
│           └── cms/
│               ├── Main.java               # Bootstrapper & Seeder Entry point
│               ├── SystemTest.java         # Automated Integration Tests
│               ├── model/                  # Entities & Enums
│               │   ├── User.java
│               │   ├── UserRole.java
│               │   ├── Complaint.java
│               │   ├── ComplaintStatus.java
│               │   ├── ComplaintPriority.java
│               │   └── ComplaintCategory.java
│               ├── repository/             # CSV File Repositories
│               │   ├── UserRepository.java
│               │   └── ComplaintRepository.java
│               ├── service/                # Business Validation Logic
│               │   ├── UserService.java
│               │   └── ComplaintService.java
│               ├── ui/                     # Swing Components & Frame Views
│               │   ├── Theme.java
│               │   ├── LoginFrame.java
│               │   ├── CustomerDashboard.java
│               │   └── AdminDashboard.java
│               ├── utility/                # Parsers & Input Checks
│               │   ├── FileManager.java
│               │   └── InputValidator.java
│               └── exception/              # Custom Exceptions
│                   ├── UserNotFoundException.java
│                   ├── ComplaintNotFoundException.java
│                   ├── UnauthorizedException.java
│                   └── InvalidInputException.java
├── data/                                   # Persistent Storage Location
│   ├── users.csv
│   └── complaints.csv
├── .gitignore                              # Git Exclusions
├── build_and_run.bat                       # Compilation & Launch Script (Windows)
└── run_tests.bat                           # Test Suite Runner (Windows)
```

---

## 5. Getting Started & Running

### Prerequisites
* **Java Development Kit (JDK) 8 or higher** (Fully compatible up to Java 25 LTS).
* Environmental Variable `JAVA_HOME` pointing to your JDK and `%JAVA_HOME%\bin` in your system `PATH`.

### Option A: Running via Automation Scripts (Recommended)
1. **Launch the Portal**: Double-click `build_and_run.bat` in your project folder, or run in PowerShell/CMD:
   ```cmd
   .\build_and_run.bat
   ```
2. **Launch Integration Tests**: Double-click `run_tests.bat` or run:
   ```cmd
   .\run_tests.bat
   ```

### Option B: Compilation via Manual Command Line
If compiling manually, execute the following commands in your terminal:
1. Compile the source tree:
   ```cmd
   mkdir bin
   javac -d bin -sourcepath src src\com\enterprise\cms\Main.java
   ```
2. Execute the application:
   ```cmd
   java -cp bin com.enterprise.cms.Main
   ```

---

## 6. Seed Accounts & Simulation Instructions

To simplify demonstration runs, the application automatically registers one Administrator account and one Customer account if the database files are empty on startup.

### 🔑 Seeding Credentials
| Role | Email Address | Password | Name |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin@cms.com` | `adminpassword` | Operations Admin |
| **Customer** | `customer@cms.com` | `customerpassword` | Jane Doe |

### 🛠️ Step-by-Step Simulation Workflow
1. **Lodge Complaint**:
   * Launch `build_and_run.bat`.
   * Log in with `customer@cms.com` and `customerpassword`.
   * Click **File New Ticket**, fill in a title and description, choose a Category (e.g., *Technical Support*) and Priority (e.g., *High*), and click **Submit**.
   * Take note of the generated ID (e.g., `CMP-20260720-4328`).
2. **Review & Claim (Admin)**:
   * Click **Sign Out** to return to the portal access screen.
   * Log in with `admin@cms.com` and `adminpassword`.
   * The dashboard dashboard shows metrics update dynamically. Go to **Manage Tickets**.
   * Locate the newly lodged complaint. Select it and click **Claim Ticket** (status moves to *In Progress*).
3. **Resolve Ticket (Admin)**:
   * Type details in the **Submit Work Resolution Log** text area (e.g. *"Resolved server packet loss by updating NIC buffering configuration"*).
   * Click **Resolve Ticket** (status updates to *Resolved*).
   * Sign out of the admin panel.
4. **Approve & Close (Customer)**:
   * Log back in as `customer@cms.com`.
   * Go to **Track My Tickets** and click on the resolved ticket.
   * Read the resolution notes in the panel.
   * Select a rating (e.g., *5 stars*), type feedback, and click **Approve & Close Ticket** (status locks into *Closed*).
