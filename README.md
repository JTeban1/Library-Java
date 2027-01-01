# 📚 Library Management System

A comprehensive Java-based library management system built with a layered architecture, featuring book management, loan tracking, user administration, and data export capabilities. Designed for library staff (Assistants and Administrators) to efficiently manage library operations.

[![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![JUnit](https://img.shields.io/badge/JUnit-5-green.svg)](https://junit.org/junit5/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🎯 Key Features

### 📖 Book Management
- Add, update, delete, and search books
- Track book availability status (Available, Loaned, Reserved, Maintenance)
- ISBN validation and duplicate prevention
- Search by title, author, genre, or ISBN

### 🔄 Loan Management
- Process book loans with due dates
- Track active, returned, and overdue loans
- Extend loan periods
- Automatic overdue detection
- Member loan history

### 👥 User Management (Admin Only)
- Create and manage library members
- Role-based access control (Admin, Assistant, Member)
- User status management (Active, Suspended, Inactive)
- Secure password handling

### 📊 Reports & Analytics
- View all books in the library
- Filter available books
- Track overdue loans
- Member loan history

### 📤 Data Export
- Export book catalog to CSV
- Export overdue loans report to CSV
- Timestamped export files in `data/exports/`

### 🔐 Security & Audit
- Role-based authentication
- Session management
- Comprehensive audit logging
- All operations tracked in `logs/audit.log`

---

## 🏗️ Architecture

The system follows a **layered architecture** pattern with clear separation of concerns:

```
┌─────────────────────────────────────────────┐
│              UI Layer (Swing)               │  ← User Interface
├─────────────────────────────────────────────┤
│           Controller Layer                  │  ← Request Handling
├─────────────────────────────────────────────┤
│            Service Layer                    │  ← Business Logic
├─────────────────────────────────────────────┤
│        DAO Layer (JDBC)                     │  ← Data Access
├─────────────────────────────────────────────┤
│           Model Layer                       │  ← Entities & DTOs
└─────────────────────────────────────────────┘
            │
            ▼
    ┌─────────────┐
    │   MySQL DB  │
    └─────────────┘
```

### **Technology Stack**
- **Language:** Java 8+
- **Database:** MySQL 8.0
- **UI Framework:** Java Swing
- **Testing:** JUnit 5 (Jupiter)
- **JDBC Driver:** MySQL Connector/J 9.4.0

---

## 📁 Project Structure

```
Template/
├── src/                          # Source code
│   ├── App.java                  # Application entry point
│   ├── config/                   # Configuration files
│   ├── controller/               # Controller layer
│   ├── dao/                      # Data Access Objects (interfaces + implementations)
│   ├── model/                    # Entity classes and enums
│   ├── service/                  # Business logic layer
│   ├── ui/                       # User interface (Swing)
│   └── util/                     # Utilities (logging, validation, exceptions)
│
├── tests/                        # Test suite
│   ├── config/                   # Test database configuration
│   └── integration/              # Integration tests
│
├── lib/                          # External libraries
│   ├── mysql-connector-j-9.4.0/  # MySQL JDBC driver
│   └── junit/                    # JUnit 5 testing framework
│
├── sql/                          # Database scripts
│   ├── schema.sql                # Database schema
│   ├── seed.sql                  # Sample data
│   └── migrate_*.sql             # Migration scripts
│
├── docs/                         # Documentation
│   ├── CLASS_DIAGRAM.md          # Architecture & class diagrams
│   ├── USE_CASES.md              # Use cases & user stories
│   ├── HOW_TO_RUN.md             # Setup & execution guide
│   └── TESTING.md                # Testing guide
│
├── data/exports/                 # CSV export files
├── logs/                         # Application logs
└── bin/                          # Compiled classes
```

---

## 🚀 Quick Start

### **Prerequisites**
- JDK 17 or higher
- MySQL Server 8.0+
- MySQL credentials with database creation privileges

### **1. Clone or Download the Project**
```bash
cd /path/to/Template
```

### **2. Set Up the Database**
```bash
# Connect to MySQL
mysql -u root -p

# Execute schema and seed scripts
source sql/schema.sql
source sql/seed.sql
```

### **3. Configure Database Connection**
Copy the local-only template and supply a restricted account for your local database:

```bash
cp src/config/database.properties.example src/config/database.properties
```

Edit the ignored file with local settings; never commit real credentials. After
compilation copy it to the classpath: `mkdir -p bin/config && cp src/config/database.properties bin/config/`.

### **4. Compile the Application**
```bash
javac -d bin -cp "lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar" \
  src/*.java src/**/*.java src/**/**/*.java src/**/**/**/*.java
```

### **5. Run the Application**
```bash
java -cp "bin:lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar" App
```

### **6. Login with Default Credentials**
- **Admin:** username: `admin` / password: `admin123`
- **Assistant:** username: `assistant` / password: `assist123`
- **Member:** username: `member1` / password: `member123`

> 📖 **Detailed instructions:** See [`docs/HOW_TO_RUN.md`](docs/HOW_TO_RUN.md)

---

## 🧪 Testing

The project includes **integration tests** that validate the complete system flow from UI controllers through to database persistence.

### **Run Tests**
```bash
bash run_integration_tests.sh --guards-only
bash run_integration_tests.sh
```

The full suite starts its own disposable local MySQL container. See
[`docs/TESTING.md`](docs/TESTING.md) for prerequisites and dependency setup.

### **Current Test Coverage**
- ✅ **Book Creation Flow** - Complete integration test validating Controller → Service → DAO → Database

### **Test Architecture**
- Uses **real components** (no mocks)
- A newly generated test schema in a disposable MySQL container
- Automatic cleanup between tests
- JUnit 5 (Jupiter) framework

> 📖 **Testing Guide:** See [`docs/TESTING.md`](docs/TESTING.md) for detailed instructions

---

## 📊 Use Cases & Features

The system supports three user roles with different permission levels:

| Role | Permissions |
|------|-------------|
| **Admin** | Full system access: manage books, loans, users, reports, exports, audit logs |
| **Assistant** | Manage books, loans, generate reports, export data (no user management) |
| **Member** | View books, borrow/return books, view own loan history |

### **Core Workflows**
1. **Book Management** - Add/Update/Delete/Search books with ISBN validation
2. **Loan Processing** - Borrow books, return books, extend due dates, track overdue items
3. **User Administration** - Create members, manage roles, suspend accounts
4. **Reporting** - Generate overdue reports, view availability, track statistics
5. **Data Export** - Export books and overdue loans to CSV format

> 📖 **Detailed Use Cases:** See [`docs/USE_CASES.md`](docs/USE_CASES.md)

---

## 🎨 System Design

### **Design Patterns Used**
- **Layered Architecture** - Clear separation of UI, Controller, Service, DAO, Model
- **DAO Pattern** - Abstract data access with interface-based design
- **Singleton Pattern** - SessionManager, DatabaseConnection
- **Factory Pattern** - Controller and Service instantiation
- **MVC Pattern** - Model-View-Controller for UI separation

### **Key Components**

#### **Controllers**
- `BookController` - Book CRUD operations
- `LoanController` - Loan management
- `UserController` - User administration
- `ExportController` - CSV data export

#### **Services**
- `BookService` - Book business logic & validation
- `LoanService` - Loan processing & rules
- `UserService` - User management & validation
- `AuthenticationService` - Login & session handling

#### **DAOs**
- `JdbcBookDao` - Book database operations
- `JdbcLoanDao` - Loan database operations
- `JdbcUserDao` - User database operations

#### **Utilities**
- `AuditLogger` - Comprehensive operation logging
- `DatabaseConnection` - Connection management
- `SessionManager` - User session tracking
- `CsvExporter` - CSV file generation
- Custom Exceptions - Structured error handling
- Validators - Input validation & authorization

> 📖 **Class Diagrams:** See [`docs/CLASS_DIAGRAM.md`](docs/CLASS_DIAGRAM.md)

---

## 🔐 Security Features

- **Authentication** - Username/password login with encrypted storage
- **Authorization** - Role-based access control enforced at service layer
- **Session Management** - Single active session per user
- **Audit Logging** - All operations logged with timestamp, user, and action
- **Input Validation** - Comprehensive validation at multiple layers
- **SQL Injection Prevention** - Prepared statements throughout

---

## 📝 Database Schema

### **Main Tables**
- **books** - Book catalog with availability tracking
- **users** - System users with roles and status
- **loans** - Loan transactions with due dates and status

### **Key Relationships**
- `loans.book_id` → `books.book_id` (Foreign Key)
- `loans.user_id` → `users.user_id` (Foreign Key)

### **Indexes**
Optimized for common queries:
- Books: title, author, genre, ISBN
- Users: username, email
- Loans: status, loan_date, due_date

> 📖 **Schema Details:** See `sql/schema.sql`

---

## 📤 Data Export

Export functionality creates timestamped CSV files:

### **Books Export**
Location: `data/exports/books_YYYYMMDD_HHMMSS.csv`
```csv
Book ID,Title,Author,ISBN,Publisher,Year,Genre,Quantity,Status
1,Clean Code,Robert C. Martin,978-0132350884,Prentice Hall,2008,Programming,5,AVAILABLE
```

### **Overdue Loans Export**
Location: `data/exports/overdue_loans_YYYYMMDD_HHMMSS.csv`
```csv
Loan ID,Book Title,Member Name,Loan Date,Due Date,Days Overdue
15,Effective Java,John Smith,2025-09-01,2025-09-15,29
```

---

## 📋 Audit Logging

All operations are logged to `logs/audit.log`:

```
[2025-10-14 18:54:27] [admin] [ADMIN] BOOK_CREATE - Book added: Clean Code
[2025-10-14 18:55:10] [assistant] [ASSISTANT] LOAN_CREATE - Loan #15 created
[2025-10-14 18:56:03] [admin] [ADMIN] REPORT_GENERATED - Report type: OVERDUE_LOANS
[2025-10-14 18:57:45] [assistant] [ASSISTANT] SEARCH_TITLE - Search term: Java
```

Logged operations include:
- User authentication (login/logout)
- CRUD operations (books, loans, users)
- Report generation
- Data exports
- Search queries
- Errors and exceptions

---

## 🛠️ Development

### **Code Style**
- Java conventions (camelCase, PascalCase)
- Comprehensive JavaDoc comments
- Clear separation of concerns
- Exception-based error handling

### **Package Structure**
```
src/
├── config/       → Configuration management
├── controller/   → Request handling & coordination
├── dao/          → Database operations
├── model/        → Domain entities
├── service/      → Business logic
├── ui/           → User interface
└── util/         → Cross-cutting concerns
```

### **Error Handling**
Custom exception hierarchy:
- `BaseAppException` - Root exception
  - `AuthenticationException` - Login failures
  - `AuthorizationException` - Permission denied
  - `BadRequestException` - Invalid input
  - `NotFoundException` - Resource not found
  - `ConflictException` - Duplicate data
  - `DataAccessException` - Database errors
  - `ServiceException` - Business logic errors

---

## 📚 Documentation

Comprehensive documentation is available in the [`docs/`](docs/) folder:

| Document | Description |
|----------|-------------|
| [`CLASS_DIAGRAM.md`](docs/CLASS_DIAGRAM.md) | System architecture, class diagrams, relationships |
| [`USE_CASES.md`](docs/USE_CASES.md) | User stories, use cases, feature specifications |
| [`HOW_TO_RUN.md`](docs/HOW_TO_RUN.md) | Installation, setup, and execution guide |
| [`TESTING.md`](docs/TESTING.md) | Testing guide, coverage, troubleshooting |


## 🐛 Troubleshooting

### **Common Issues**

**Database Connection Failed**
```bash
# Verify MySQL is running
sudo systemctl status mysql

# Check connection
mysql -u root -p -e "SELECT 1;"
```

**Compilation Errors**
```bash
# Ensure JDK is installed
javac -version

# Clean and recompile
rm -rf bin/*
javac -d bin -cp "lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar" src/**/*.java
```

**Tests Failing**

Run `bash run_integration_tests.sh --guards-only` to check configuration; the
full runner creates a new container each run. Do not issue manual DROP commands
against an existing database.

> 📖 **More solutions:** See [`docs/HOW_TO_RUN.md`](docs/HOW_TO_RUN.md) and [`docs/TESTING.md`](docs/TESTING.md)


## 🙏 Acknowledgments

- MySQL for robust database management
- JUnit 5 for comprehensive testing framework
- Java Swing for UI capabilities
- All contributors and users of this system

<div align="center">

**Built with ❤️ using Java, MySQL, and JUnit**

[Documentation](docs/) • [Testing Guide](docs/TESTING.md) • [Architecture](docs/CLASS_DIAGRAM.md) • [Use Cases](docs/USE_CASES.md)

</div>
