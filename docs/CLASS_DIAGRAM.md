# Library Management System - Class Diagram

## 📊 System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         UI Layer                                 │
│  BookUI │ LoanUI │ UserUI │ ReportsUI │ ExportUI │ MainMenu    │
└────────────────────────────┬────────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                      Controller Layer                            │
│  BookController │ LoanController │ UserController │ ExportCtrl  │
└────────────────────────────┬────────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                       Service Layer                              │
│  BookService │ LoanService │ UserService │ AuthenticationSvc   │
└────────────────────────────┬────────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                         DAO Layer                                │
│  BookDao │ LoanDao │ UserDao (Interfaces)                       │
│  JdbcBookDao │ JdbcLoanDao │ JdbcUserDao (Implementations)      │
└────────────────────────────┬────────────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────────────┐
│                       Model Layer                                │
│  Book │ Loan │ User + Enums + Utilities                         │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📦 Model Layer - Entity Classes

### **Book**
```
┌─────────────────────────────┐
│         Book                │
├─────────────────────────────┤
│ - bookId: String            │
│ - title: String             │
│ - author: String            │
│ - isbn: String              │
│ - publisher: String         │
│ - yearPublished: int        │
│ - genre: String             │
│ - quantity: int             │
│ - availabilityStatus: Enum  │
├─────────────────────────────┤
│ + getters/setters()         │
│ + toString(): String        │
│ + equals(): boolean         │
│ + hashCode(): int           │
└─────────────────────────────┘
```

### **Loan**
```
┌─────────────────────────────┐
│         Loan                │
├─────────────────────────────┤
│ - loanId: Integer           │
│ - bookId: Integer           │
│ - userId: Integer           │
│ - loanDate: LocalDate       │
│ - dueDate: LocalDate        │
│ - returnDate: LocalDate     │
│ - status: LoanStatus        │
│ + DEFAULT_LOAN_PERIOD: int  │
├─────────────────────────────┤
│ + getters/setters()         │
│ + isActive(): boolean       │
│ + isOverdue(): boolean      │
│ + getDaysUntilDue(): long   │
│ + extendDueDate(int): void  │
│ + markAsReturned(): void    │
│ + toString(): String        │
│ + equals(): boolean         │
│ + hashCode(): int           │
└─────────────────────────────┘
```

### **User** (Consolidated - replaces Member)
```
┌─────────────────────────────┐
│         User                │
├─────────────────────────────┤
│ - userId: Integer           │
│ - username: String          │
│ - password: String          │
│ - fullName: String          │
│ - email: String             │
│ - status: String            │
│ - role: UserRole            │
├─────────────────────────────┤
│ + getters/setters()         │
│ + isAdmin(): boolean        │
│ + isAssistant(): boolean    │
│ + isMember(): boolean       │
│ + toString(): String        │
│ + equals(): boolean         │
│ + hashCode(): int           │
└─────────────────────────────┘
```

---

## 🎯 Enumerations

### **AvailabilityStatus**
```
┌─────────────────────────────┐
│   AvailabilityStatus        │
├─────────────────────────────┤
│ AVAILABLE                   │
│ LOANED                      │
│ RESERVED                    │
│ MAINTENANCE                 │
└─────────────────────────────┘
```

### **LoanStatus**
```
┌─────────────────────────────┐
│      LoanStatus             │
├─────────────────────────────┤
│ ACTIVE                      │
│ RETURNED                    │
│ OVERDUE                     │
└─────────────────────────────┘
```

### **UserRole**
```
┌─────────────────────────────┐
│       UserRole              │
├─────────────────────────────┤
│ ADMIN                       │
│ ASSISTANT                   │
│ MEMBER                      │
└─────────────────────────────┘
```

---

## 🔌 DAO Layer - Data Access Objects

### **DAO Interface Pattern**
```
┌─────────────────────────────────────────────────────┐
│              BookDao (Interface)                    │
├─────────────────────────────────────────────────────┤
│ + create(book: Book): Book                          │
│ + findById(id: String): Book                        │
│ + findAll(): List<Book>                             │
│ + update(book: Book): void                          │
│ + delete(id: String): void                          │
│ + findByTitle(title: String): List<Book>           │
│ + findByAuthor(author: String): List<Book>         │
│ + findByGenre(genre: String): List<Book>           │
└─────────────────────────────────────────────────────┘
                         △
                         │ implements
                         │
┌─────────────────────────────────────────────────────┐
│         JdbcBookDao (Implementation)                │
├─────────────────────────────────────────────────────┤
│ - connection: Connection                            │
├─────────────────────────────────────────────────────┤
│ + create(book: Book): Book                          │
│ + findById(id: String): Book                        │
│ + findAll(): List<Book>                             │
│ + update(book: Book): void                          │
│ + delete(id: String): void                          │
│ + findByTitle(title: String): List<Book>           │
│ + findByAuthor(author: String): List<Book>         │
│ + findByGenre(genre: String): List<Book>           │
│ - extractBookFromResultSet(rs: ResultSet): Book     │
└─────────────────────────────────────────────────────┘
```

**Similar pattern applies to:**
- LoanDao / JdbcLoanDao
- UserDao / JdbcUserDao

---

## 🔧 Service Layer - Business Logic

### **Service Class Pattern**
```
┌─────────────────────────────────────────────────────┐
│              BookService                            │
├─────────────────────────────────────────────────────┤
│ - bookDao: BookDao                                  │
├─────────────────────────────────────────────────────┤
│ + createBook(book: Book): Book                      │
│ + getBook(id: String): Book                         │
│ + listAllBooks(): List<Book>                        │
│ + updateBook(book: Book): void                      │
│ + deleteBook(id: String): void                      │
│ + searchBooksByTitle(title: String): List<Book>    │
│ + searchBooksByAuthor(author: String): List<Book>  │
│ + searchBooksByGenre(genre: String): List<Book>    │
│ + isBookAvailable(bookId: String): boolean          │
└─────────────────────────────────────────────────────┘
```

### **LoanService (Complex Logic)**
```
┌─────────────────────────────────────────────────────┐
│              LoanService                            │
├─────────────────────────────────────────────────────┤
│ - loanDao: LoanDao                                  │
│ - bookDao: BookDao                                  │
│ - userDao: UserDao                                  │
│ - bookService: BookService                          │
│ - userService: UserService                          │
├─────────────────────────────────────────────────────┤
│ + createLoan(loan: Loan): void                      │
│ + returnBook(loanId: Integer): void                 │
│ + getLoan(id: Integer): Loan                        │
│ + listAllLoans(): List<Loan>                        │
│ + listLoansByUser(userId: Integer): List<Loan>     │
│ + listLoansByBook(bookId: Integer): List<Loan>     │
│ + listActiveLoans(): List<Loan>                     │
│ + listOverdueLoans(): List<Loan>                    │
│ + extendLoan(loanId: Integer, days: int): void     │
└─────────────────────────────────────────────────────┘
```

### **ExportController (CSV Export)**
```
┌─────────────────────────────────────────────────────┐
│            ExportController                         │
├─────────────────────────────────────────────────────┤
│ - bookService: BookService                          │
│ - loanService: LoanService                          │
├─────────────────────────────────────────────────────┤
│ + exportBooks(): String                             │
│ + exportOverdueLoans(): String                      │
│ + getExportDirectory(): String                      │
└─────────────────────────────────────────────────────┘
```

---

## 🎮 Controller Layer - Request Handling

### **Controller Pattern**
```
┌─────────────────────────────────────────────────────┐
│            BookController                           │
├─────────────────────────────────────────────────────┤
│ - bookService: BookService                          │
├─────────────────────────────────────────────────────┤
│ + createBook(book: Book): Book                      │
│ + getBook(id: String): Book                         │
│ + listAllBooks(): List<Book>                        │
│ + updateBook(book: Book): void                      │
│ + deleteBook(id: String): void                      │
│ + searchBooks(query: String): List<Book>           │
└─────────────────────────────────────────────────────┘
```

**Similar pattern for:**
- LoanController
- UserController
- ExportController

---

## 🖥️ UI Layer - User Interface Components

### **UI Component Pattern**
```
┌─────────────────────────────────────────────────────┐
│               BookUI                                │
├─────────────────────────────────────────────────────┤
│ - bookController: BookController                    │
├─────────────────────────────────────────────────────┤
│ + handleBookMenu(): void                            │
│ + createBook(): void                                │
│ + viewAllBooks(): void                              │
│ + searchBooks(): void                               │
│ + updateBook(): void                                │
│ + deleteBook(): void                                │
│ - formatBookList(books: List<Book>): String         │
│ - formatBookDetails(book: Book): String             │
└─────────────────────────────────────────────────────┘
```

### **ExportUI (CSV Export)**
```
┌─────────────────────────────────────────────────────┐
│               ExportUI                              │
├─────────────────────────────────────────────────────┤
│ - exportController: ExportController                │
├─────────────────────────────────────────────────────┤
│ + handleExportMenu(): void                          │
│ - exportBooks(): void                               │
│ - exportOverdueLoans(): void                        │
│ - showExportMenu(): int                             │
└─────────────────────────────────────────────────────┘
```

### **MainMenu**
```
┌─────────────────────────────────────────────────────┐
│               MainMenu                              │
├─────────────────────────────────────────────────────┤
│ + show(): int                                       │
│ + showReportsMenu(): int                            │
└─────────────────────────────────────────────────────┘
```

### **MessageDialog**
```
┌─────────────────────────────────────────────────────┐
│            MessageDialog                            │
├─────────────────────────────────────────────────────┤
│ + showInfo(message: String): void                   │
│ + showError(message: String): void                  │
│ + showWarning(message: String): void                │
│ + showConfirmation(message: String): boolean        │
│ + showInput(message: String): String                │
└─────────────────────────────────────────────────────┘
```

---

## 🛠️ Utility Layer

### **DatabaseConnection**
```
┌─────────────────────────────────────────────────────┐
│          DatabaseConnection                         │
├─────────────────────────────────────────────────────┤
│ - URL: String                                       │
│ - USER: String                                      │
│ - PASSWORD: String                                  │
├─────────────────────────────────────────────────────┤
│ + getConnection(): Connection                       │
│ + testConnection(): boolean                         │
│ + closeConnection(conn: Connection): void           │
└─────────────────────────────────────────────────────┘
```

### **SessionManager (Singleton)**
```
┌─────────────────────────────────────────────────────┐
│            SessionManager                           │
├─────────────────────────────────────────────────────┤
│ - instance: SessionManager                          │
│ - currentUser: User                                 │
├─────────────────────────────────────────────────────┤
│ + getInstance(): SessionManager                     │
│ + setCurrentUser(user: User): void                  │
│ + getCurrentUser(): User                            │
│ + clearSession(): void                              │
│ + isAuthenticated(): boolean                        │
└─────────────────────────────────────────────────────┘
```

### **AuditLogger (Audit Trail)**
```
┌─────────────────────────────────────────────────────┐
│             AuditLogger                             │
├─────────────────────────────────────────────────────┤
│ - LOG_FILE: String                                  │
│ - TIMESTAMP_FORMAT: DateTimeFormatter               │
├─────────────────────────────────────────────────────┤
│ + log(action: String, details: String): void        │
│ + logAuthentication(username, success): void        │
│ + logLogout(): void                                 │
│ + logBookOperation(op: String, details): void       │
│ + logLoanOperation(op: String, details): void       │
│ + logUserOperation(op: String, details): void       │
│ + logReportGeneration(reportType: String): void     │
│ + logSearch(type: String, term: String): void       │
│ + logError(operation: String, error: String): void  │
└─────────────────────────────────────────────────────┘
```

### **CsvExporter (Data Export)**
```
┌─────────────────────────────────────────────────────┐
│             CsvExporter                             │
├─────────────────────────────────────────────────────┤
│ - EXPORT_DIR: String                                │
│ - TIMESTAMP_FORMAT: DateTimeFormatter               │
│ - DATE_FORMAT: DateTimeFormatter                    │
├─────────────────────────────────────────────────────┤
│ + exportBooks(books: List<Book>): String            │
│ + exportOverdueLoans(loans: List<Loan>): String     │
│ + getExportDirectory(): String                      │
│ - escapeCsv(value: String): String                  │
└─────────────────────────────────────────────────────┘
```

### **Exception Hierarchy**
```
┌─────────────────────────────────────────────────────┐
│          BaseAppException                           │
│          (extends RuntimeException)                 │
└──────────────────┬──────────────────────────────────┘
                   │
        ┌──────────┼──────────┬──────────────┐
        │          │          │              │
┌───────▼────┐ ┌──▼──────┐ ┌─▼──────────┐ ┌─▼──────────┐
│BadRequest  │ │Not      │ │Conflict    │ │DataAccess  │
│Exception   │ │Found    │ │Exception   │ │Exception   │
└────────────┘ │Exception│ └────────────┘ └────────────┘
               └─────────┘
               
               ┌─────────────┐
               │Service      │
               │Exception    │
               └─────────────┘
```

---

## 🔗 Key Relationships

### **Entity Relationships**
```
     Book ──────── Loan ──────── User
      │              │             │
      │              │             │
      └──── AvailabilityStatus   UserRole
                     │
                     ├──── LoanStatus
                     │
                     └──── dueDate (LocalDate)
```

### **Dependency Flow**
```
UI → Controller → Service → DAO → Database
                            ↓
                          Model
```

### **Exception Flow**
```
DAO (DataAccessException)
  ↓
Service (ServiceException)
  ↓
Controller (catches & handles)
  ↓
UI (displays to user)
```

---

## 📊 Package Structure

```
src/
├── App.java                    # Main entry point
├── config/                     # Configuration
│   ├── DatabaseConfig.java
│   └── database.properties
├── model/                      # Entities & Enums
│   ├── Book.java
│   ├── Loan.java               # With dueDate field
│   ├── User.java               # Consolidated (includes member data)
│   ├── AvailabilityStatus.java
│   ├── LoanStatus.java
│   └── UserRole.java
├── dao/                        # Data Access Layer
│   ├── BookDao.java            # Interfaces
│   ├── LoanDao.java
│   ├── UserDao.java
│   └── impl/                   # Implementations
│       ├── JdbcBookDao.java
│       ├── JdbcLoanDao.java
│       └── JdbcUserDao.java
├── service/                    # Business Logic
│   ├── AuthenticationService.java
│   ├── BookService.java
│   ├── LoanService.java
│   └── UserService.java
├── controller/                 # Request Handlers
│   ├── BookController.java
│   ├── ExportController.java   # CSV exports
│   ├── LoanController.java
│   └── UserController.java
├── ui/                         # User Interface
│   ├── MainMenu.java
│   ├── MessageDialog.java
│   ├── LoginUI.java
│   ├── BookUI.java
│   ├── LoanUI.java
│   ├── UserUI.java
│   ├── ReportsUI.java
│   └── ExportUI.java           # CSV export menu
└── util/                       # Utilities
    ├── AuditLogger.java        # Audit trail logging
    ├── CsvExporter.java        # CSV file generation
    ├── DatabaseConnection.java
    ├── SessionManager.java     # User session management
    ├── exception/
    │   ├── BaseAppException.java
    │   ├── AuthenticationException.java
    │   ├── BadRequestException.java
    │   ├── NotFoundException.java
    │   ├── ConflictException.java
    │   ├── DataAccessException.java
    │   ├── ServiceException.java
    │   └── UnauthorizedException.java
    └── validation/
        ├── AuthorizationValidator.java
        ├── BookValidator.java
        ├── CommonValidator.java
        ├── LoanValidator.java
        └── UserValidator.java
```

---

## 🎯 Design Patterns Used

| Pattern | Implementation | Purpose |
|---------|----------------|---------|
| **DAO Pattern** | BookDao/JdbcBookDao | Separate data access logic |
| **Singleton** | DatabaseConnection | Single DB connection instance |
| **Layered Architecture** | 5 layers | Separation of concerns |
| **Dependency Injection** | Constructor injection | Loose coupling |
| **Factory Pattern** | Service/Controller creation | Object creation |
| **Strategy Pattern** | Multiple DAO implementations | Flexible data access |

---

## 📈 Class Count Summary

- **Model Classes**: 6 (3 entities + 3 enums)
- **DAO Interfaces**: 3
- **DAO Implementations**: 3
- **Service Classes**: 4 (BookService, LoanService, UserService, AuthenticationService)
- **Controller Classes**: 4 (BookController, LoanController, UserController, ExportController)
- **UI Components**: 7 (MainMenu, MessageDialog, LoginUI, BookUI, LoanUI, UserUI, ReportsUI, ExportUI)
- **Utility Classes**: 4 (DatabaseConnection, SessionManager, AuditLogger, CsvExporter)
- **Exception Classes**: 8
- **Validation Classes**: 5
- **Configuration**: 1

**Total: ~45 classes + 1 main entry point = 46 compiled classes**

---

## ✨ New Features (Added)

1. **Audit Logging System**
   - All user operations logged to `logs/audit.log`
   - Tracks authentication, CRUD operations, searches, reports

2. **CSV Export Functionality**
   - Export books to CSV
   - Export overdue loans to CSV
   - Timestamp-based file naming

3. **Session Management**
   - Singleton pattern for user sessions
   - Track current logged-in user

4. **Due Date Management**
   - Loans now have explicit due dates
   - Support for loan extensions
   - Overdue detection based on due dates

5. **Consolidated User Model**
   - Removed separate Member entity
   - Users table handles all user types (Admin, Assistant, Member)
   - Simplified architecture
