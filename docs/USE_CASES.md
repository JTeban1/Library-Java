# Library Management System - Use Cases

## 👥 Actors

| Actor | Description | Role |
|-------|-------------|------|
| **Assistant** | Library staff managing operations, books, loans, reports, and CSV exports | Staff system user |
| **Admin** | System administrator with full system access including user management and audit logs | Full access to system |
| **Member** | Library member borrowing books and viewing personal loan history | Limited access user |
| **System** | Automated processes including audit logging | Background operations |

---

## 📚 Use Case Overview

### **Primary Use Cases**
1. Manage Books (Add, Update, Delete, Search)
2. Manage Loans (Borrow, Return, Extend, View)
3. Manage Users (Add, Update, View - Admin only)
4. Generate Reports (Overdue Loans, Available Books)
5. Export Data (Books CSV, Overdue Loans CSV)
6. System Operations (Login, Logout, Audit Logging)

---

## 🎯 **Use Case Diagram**

```
                    Library Management System
                    
    Administrator                    Assistant                      Member
         |                              |                              |
         |──── UC-001: Add Book         |──── UC-001: Add Book         |
         |──── UC-002: Update Book      |──── UC-002: Update Book      |
         |──── UC-003: Delete Book      |──── UC-003: Delete Book      |
         |──── UC-004: View Books       |──── UC-004: View Books       |──── UC-011: Search Books
         |                              |                              |
         |──── UC-007: Borrow Book      |──── UC-007: Borrow Book      |──── UC-007: Borrow Book
         |──── UC-008: Return Book      |──── UC-008: Return Book      |──── UC-008: Return Book
         |──── UC-009: View Loans       |──── UC-009: View Loans       |──── UC-009: View Own Loans
         |──── UC-010: Extend Loan      |──── UC-010: Extend Loan      |
         |                              |                              |
         |──── UC-012: Generate Reports |──── UC-012: Generate Reports |
         |──── UC-017: View Audit Logs  |                              |
         |──── UC-018: Export Books CSV |──── UC-018: Export Books CSV |
         |──── UC-019: Export Overdue   |──── UC-019: Export Overdue   |
         |                              |                              |
         |──── UC-014: Manage Users     |                              |──── UC-013: View Profile
         |                              |                              |
         |──── UC-015: Login ──────────────── UC-015: Login ──────────────── UC-015: Login
         |──── UC-016: Logout ─────────────── UC-016: Logout ─────────────── UC-016: Logout
```

---

## � **Use Case 1: Manage Books**

### **UC-001: Create Book**

**Actor:** Assistant, Admin

**Preconditions:** 
- User is logged into the system
- User has permission to create books

**Main Flow:**
1. User selects "Manage Books" → "Add New Book"
2. System displays book creation form
3. User enters book details:
   - Title (required)
   - Author (required)
   - ISBN (optional, unique)
   - Publisher (optional)
   - Year Published (optional)
   - Genre (required)
   - Quantity (default: 1)
4. User submits the form
5. System validates input data
6. System generates unique Book ID
7. System sets availability status to "AVAILABLE"
8. System saves book to database
9. System displays success message

**Postconditions:**
- New book is created in the system
- Book is available for borrowing

**Alternative Flows:**
- **5a.** Invalid data: System shows error message, returns to step 3
- **5b.** Duplicate ISBN: System shows error, returns to step 3

---

### **UC-002: Search Books**

**Actor:** Assistant, Admin, Member

**Preconditions:** None

**Main Flow:**
1. User selects "Manage Books" → "Search Books"
2. System displays search options:
   - Search by Title
   - Search by Author
   - Search by Genre
3. User enters search criteria
4. System queries database
5. System displays matching books with:
   - Book ID
   - Title
   - Author
   - Genre
   - Availability Status
6. User can select a book to view details

**Postconditions:**
- Search results are displayed

**Alternative Flows:**
- **4a.** No results found: System displays "No books found"

---

### **UC-003: Update Book**

**Actor:** Assistant, Admin

**Preconditions:**
- Book exists in the system
- User has update permissions

**Main Flow:**
1. User searches for a book
2. User selects book to update
3. System displays current book details
4. User modifies fields (title, author, quantity, etc.)
5. User submits changes
6. System validates data
7. System updates database
8. System displays success message

**Postconditions:**
- Book information is updated

**Alternative Flows:**
- **6a.** Invalid data: System shows error, returns to step 4

---

### **UC-004: Delete Book**

**Actor:** Admin

**Preconditions:**
- Book exists
- Book has no active loans

**Main Flow:**
1. User searches for book
2. User selects "Delete Book"
3. System checks for active loans
4. System displays confirmation dialog
5. User confirms deletion
6. System removes book from database
7. System displays success message

**Postconditions:**
- Book is removed from system

**Alternative Flows:**
- **3a.** Book has active loans: System shows error, operation cancelled

---

## � Use Case 2: Manage Loans

### **UC-007: Borrow Book**

**Actor:** Assistant, Admin, Member

**Preconditions:**
- Book is available (status = AVAILABLE, available_copies > 0)
- User is active (status = ACTIVE)
- User has no overdue loans

**Main Flow:**
1. User selects "Manage Loans" → "Borrow Book"
2. System prompts for Book ID
3. User enters Book ID
4. System validates book availability
5. System prompts for User ID (or uses current member ID)
6. User enters User ID
7. System validates user status
8. System generates Loan ID
9. System sets loan date to current date
10. System calculates due date (loan_date + 14 days)
11. System sets loan status to "ACTIVE"
12. System updates book status to "BORROWED"
13. System decrements available_copies
14. System saves loan to database
15. System logs operation to audit log
16. System displays success message with loan details (including due date)

**Postconditions:**
- Loan is created with due date
- Book status changed to "BORROWED"
- Available copies decremented
- User has active loan
- Operation logged in audit trail

**Alternative Flows:**
- **4a.** Book not available: System shows error, operation cancelled
- **7a.** User suspended: System shows error, operation cancelled
- **7b.** User has overdue loans: System shows warning, operation cancelled

---

### **UC-008: Return Book**

**Actor:** Assistant

**Preconditions:**
- Loan exists and is active

**Main Flow:**
1. User selects "Manage Loans" → "Return Book"
2. System prompts for Loan ID
3. User enters Loan ID
4. System retrieves loan details
5. System displays loan information
6. User confirms return
7. System sets return date to current date
8. System sets loan status to "RETURNED"
9. System updates book status to "AVAILABLE"
10. System saves changes
11. System displays success message

**Postconditions:**
- Loan is marked as returned
- Book is available again

**Alternative Flows:**
- **4a.** Loan not found: System shows error
- **8a.** Book damaged: System prompts for maintenance, sets book to "MAINTENANCE"

---

### **UC-009: View Overdue Loans**

**Actor:** Assistant, Admin

**Preconditions:** None

**Main Flow:**
1. User selects "Reports" → "Overdue Loans"
2. System queries database for loans with status "OVERDUE"
3. System displays list showing:
   - Loan ID
   - Book title
   - Member name
   - Loan date
   - Status
4. User can select loan for details

**Postconditions:**
- Overdue loans are displayed

**Alternative Flows:**
- **2a.** No overdue loans: System displays "No overdue loans. Great!"

---

### **UC-010: Extend Loan**

**Actor:** Assistant, Admin

**Preconditions:**
- Loan exists and status is ACTIVE
- Loan is not already returned

**Main Flow:**
1. User searches for active loan by ID
2. User selects "Extend Loan"
3. System displays current loan details including current due date
4. System prompts for number of days to extend
5. User enters extension days (e.g., 7, 14)
6. User confirms extension
7. System validates loan is still active
8. System extends due date by specified days (due_date + extension_days)
9. System updates loan record in database
10. System logs extension operation to audit log
11. System displays success message with new due date

**Postconditions:**
- Loan due date is extended
- Extension logged in audit trail

**Alternative Flows:**
- **7a.** Loan already returned: System shows error, operation cancelled
- **7b.** Invalid extension days: System shows error, returns to step 4

---

## 👤 Use Case 4: Manage Users

### **UC-011: Create User Account**

**Actor:** Admin

**Preconditions:** User is admin

**Main Flow:**
1. Admin selects "Manage Users" → "Create User"
2. System displays user creation form
3. Admin enters:
   - Username (unique)
   - Password
   - Email
   - Role (ADMIN, ASSISTANT, MEMBER)
4. Admin submits form
5. System validates data
6. System hashes password
7. System generates User ID
8. System saves user to database
9. System displays success message

**Postconditions:**
- New user account is created

**Alternative Flows:**
- **5a.** Username exists: System shows error
- **5b.** Weak password: System shows error

---

### **UC-012: Update User Role**

**Actor:** Admin

**Preconditions:** User exists

**Main Flow:**
1. Admin searches for user
2. Admin selects "Update User"
3. System displays user details
4. Admin changes role
5. Admin submits change
6. System updates database
7. System displays success message

**Postconditions:**
- User role is updated

---

## 📊 Use Case 5: Generate Reports

### **UC-013: Books Report**

**Actor:** Assistant, Admin

**Main Flow:**
1. User selects "Reports" → "Books Report"
2. System calculates statistics:
   - Total books
   - Available books
   - Loaned books
   - Reserved books
   - Maintenance books
   - Books by genre
3. System displays formatted report

**Postconditions:**
- Report is displayed

---

### **UC-014: Members Report**

**Actor:** Assistant, Admin

**Main Flow:**
1. User selects "Reports" → "Members Report"
2. System calculates:
   - Total members
   - Active members
   - Suspended members
   - Inactive members
3. System displays report

**Postconditions:**
- Report is displayed

---

### **UC-015: Loans Report**

**Actor:** Assistant, Admin

**Main Flow:**
1. User selects "Reports" → "Loans Report"
2. System calculates:
   - Total loans
   - Active loans
   - Returned loans
   - Overdue loans
3. System displays report

**Postconditions:**
- Report is displayed

---

### **UC-016: Popular Books Report**

**Actor:** Assistant, Admin

**Main Flow:**
1. User selects "Reports" → "Popular Books"
2. System counts loan history per book
3. System sorts by loan count (descending)
4. System displays top 10 most borrowed books with:
   - Book title
   - Author
   - Times borrowed
5. User views report

**Postconditions:**
- Popular books report is displayed

---

## 🔄 System Use Cases

### **UC-017: Automatic Overdue Detection**

**Actor:** System

**Trigger:** Daily scheduled task

**Main Flow:**
1. System retrieves all active loans
2. For each loan, system checks if overdue
3. If overdue, system updates loan status to "OVERDUE"
4. System logs changes

**Postconditions:**
- Overdue loans are flagged

---

### **UC-018: Export Books to CSV**

**Actor:** Assistant, Admin

**Preconditions:** 
- User is logged in with Admin or Assistant role
- Books exist in the database

**Main Flow:**
1. User selects "CSV Exports" from main menu
2. User selects "Export Books"
3. System retrieves all books from database
4. System generates CSV file with columns:
   - Book ID
   - Title
   - Author
   - ISBN
   - Publication Year
   - Available Copies
   - Total Copies
   - Status
5. System creates filename with timestamp: books_YYYYMMDD_HHMMSS.csv
6. System saves file to data/exports/ directory
7. System logs export operation to audit log
8. System displays success message with file path

**Postconditions:**
- CSV file is generated in data/exports/
- Export operation is logged in audit trail

**Alternative Flows:**
- **3a.** No books in database: System creates empty CSV with headers only
- **6a.** Export directory doesn't exist: System creates directory

---

### **UC-019: Export Overdue Loans to CSV**

**Actor:** Assistant, Admin

**Preconditions:** 
- User is logged in with Admin or Assistant role

**Main Flow:**
1. User selects "CSV Exports" from main menu
2. User selects "Export Overdue Loans"
3. System retrieves all overdue loans (where due_date < current_date AND status = ACTIVE)
4. System generates CSV file with columns:
   - Loan ID
   - Book ID
   - Book Title
   - User ID
   - User Name
   - Loan Date
   - Due Date
   - Days Overdue
   - Status
5. System creates filename with timestamp: overdue_loans_YYYYMMDD_HHMMSS.csv
6. System saves file to data/exports/ directory
7. System logs export operation to audit log
8. System displays success message with file path

**Postconditions:**
- CSV file is generated in data/exports/
- Export operation is logged in audit trail

**Alternative Flows:**
- **3a.** No overdue loans: System creates empty CSV with headers only
- **6a.** Export directory doesn't exist: System creates directory

---

### **UC-020: Audit Trail Logging**

**Actor:** System

**Trigger:** Any user operation

**Main Flow:**
1. User performs any operation (login, CRUD, search, report, export)
2. System captures:
   - Timestamp (yyyy-MM-dd HH:mm:ss)
   - Username
   - User role
   - Action performed
   - Additional details (IDs, parameters, etc.)
3. System formats log entry
4. System appends to logs/audit.log file
5. System ensures log directory exists

**Postconditions:**
- Operation is recorded in audit log
- Log file is updated

**Logged Operations:**
- Authentication (login/logout)
- Book operations (add, update, delete, search)
- Loan operations (borrow, return, extend)
- User management operations
- Report generation
- CSV exports
- Errors and exceptions

---

### **UC-021: Database Connection Test**

**Actor:** System

**Trigger:** Application startup

**Main Flow:**
1. System loads database configuration
2. System attempts connection
3. System validates connection
4. System displays status

**Postconditions:**
- Connection status is known

**Alternative Flows:**
- **3a.** Connection fails: System shows error dialog, exits application

---

## 📋 Use Case Summary Table

| ID | Use Case Name | Actor | Priority | Complexity |
|----|---------------|-------|----------|------------|
| UC-001 | Create Book | Assistant, Admin | High | Low |
| UC-002 | Search Books | All | High | Medium |
| UC-003 | Update Book | Assistant, Admin | Medium | Low |
| UC-004 | Delete Book | Admin | Low | Medium |
| UC-007 | Borrow Book | Assistant, Admin, Member | High | High |
| UC-008 | Return Book | Assistant, Admin | High | Medium |
| UC-009 | View Overdue Loans | Assistant, Admin | High | Low |
| UC-010 | Extend Loan | Assistant, Admin | Medium | Medium |
| UC-011 | Create User Account | Admin | Medium | Low |
| UC-012 | Update User Role | Admin | Low | Low |
| UC-013 | Books Report | Assistant, Admin | Medium | Low |
| UC-014 | Users Report | Assistant, Admin | Medium | Low |
| UC-015 | Loans Report | Assistant, Admin | High | Low |
| UC-016 | Popular Books Report | Assistant, Admin | Low | Medium |
| UC-017 | Auto Overdue Detection | System | High | Medium |
| UC-018 | Export Books CSV | Assistant, Admin | Medium | Low |
| UC-019 | Export Overdue Loans CSV | Assistant, Admin | Medium | Low |
| UC-020 | Audit Trail Logging | System | High | Low |
| UC-021 | Connection Test | System | High | Low |

---

## 🎯 Use Case Priorities

### **High Priority (Must Have)**
- UC-001: Create Book
- UC-002: Search Books
- UC-007: Borrow Book (with due dates)
- UC-008: Return Book
- UC-009: View Overdue Loans
- UC-015: Loans Report
- UC-017: Auto Overdue Detection
- UC-020: Audit Trail Logging
- UC-021: Connection Test

### **Medium Priority (Should Have)**
- UC-003: Update Book
- UC-010: Extend Loan (extends due date)
- UC-011: Create User Account
- UC-013: Books Report
- UC-014: Users Report
- UC-016: Popular Books Report
- UC-018: Export Books CSV
- UC-019: Export Overdue Loans CSV

### **Low Priority (Nice to Have)**
- UC-004: Delete Book
- UC-012: Update User Role

---

## 🔗 Use Case Relationships

```
         Manage Books
              │
    ┌─────────┼─────────┐
    │         │         │
UC-001    UC-002    UC-003    UC-004
Create    Search    Update    Delete
  │         │         │
  │         └─────────┼─────────────┐
  │                   │             │
  └───────────────────┼─────────────┼───► Book Entity
                      │             │
                   UC-007        UC-008
                   Borrow        Return
                      │             │
                      └─────┬───────┘
                            │
                      Manage Loans ◄─── UC-009 (Overdue)
                            │           UC-010 (Extend)
                            │
                      Manage Members
                            │
                      ┌─────┴─────┐
                   UC-005      UC-006
                   Register    Update
```

---

## 💼 Business Rules

1. **Book Borrowing Rules:**
   - A book must be AVAILABLE to be borrowed (status = AVAILABLE)
   - Book must have available_copies > 0
   - User must be ACTIVE to borrow
   - Users with overdue loans cannot borrow new books

2. **User Rules:**
   - Email and username must be unique
   - All users consolidated in users table (no separate members table)
   - User roles: ADMIN, ASSISTANT, MEMBER
   - Only ADMIN can create and manage user accounts
   - Password must be hashed

3. **Loan Rules:**
   - Each loan has a loan date, due date, and optional return date
   - Default loan period: 14 days (configurable via Loan.DEFAULT_LOAN_PERIOD)
   - Due date = loan_date + 14 days
   - Loan status: ACTIVE, RETURNED, OVERDUE
   - A loan is overdue if current_date > due_date AND status = ACTIVE
   - Loans can be extended by adding days to due date
   - Only ACTIVE loans can be extended

4. **Deletion Rules:**
   - Books with active loans cannot be deleted
   - Users with active loans cannot be deleted
   - Users with ADMIN role require special permission to delete

5. **CSV Export Rules:**
   - Only ADMIN and ASSISTANT roles can export CSV files
   - CSV files saved to data/exports/ with timestamp naming
   - Empty CSVs generated if no data exists (headers only)

6. **Audit Logging Rules:**
   - All user operations are automatically logged
   - Log format: [timestamp] [username] [role] ACTION - details
   - Logs stored in logs/audit.log
   - Logged operations: authentication, CRUD, searches, reports, exports, errors

---

## 🎬 Typical User Workflow

### **Daily Assistant Workflow:**

```
1. Start Application → Login (UC-015)
   ↓
2. View Overdue Loans Report (UC-009)
   ↓
3. Process Book Returns (UC-008)
   ↓
4. Process New Borrowings with due dates (UC-007)
   ↓
5. Extend Loans if needed (UC-010)
   ↓
6. Add New Books (UC-001)
   ↓
7. Export Overdue Loans CSV (UC-019) - Optional
   ↓
8. Logout (System logs all actions)
   ↓
7. Generate End-of-Day Reports
   ↓
8. Exit Application
```

### **Member Borrowing Workflow:**

```
Member comes to library
   ↓
Assistant: Search for book (UC-002)
   ↓
Book found and available?
   ↓ Yes
Assistant: Enter book ID and user ID
   ↓
System validates user is active and has no overdue loans
   ↓ Valid
Assistant: Borrow book (UC-007)
   ↓
System creates loan with due date (current date + 14 days)
   ↓
System updates book status to BORROWED
   ↓
System logs operation to audit trail
   ↓
Member receives book with due date notification
```

### **Admin Monthly Workflow:**

```
1. Login as Admin
   ↓
2. Review Audit Logs (logs/audit.log)
   ↓
3. Generate Reports (UC-013, UC-014, UC-015)
   ↓
4. Export Books CSV (UC-018)
   ↓
5. Export Overdue Loans CSV (UC-019)
   ↓
6. Manage User Accounts (UC-011, UC-012)
   ↓
7. Review System Statistics
   ↓
8. Logout
```

---

## 📊 Success Metrics

- **Book Management:** 95% of books catalogued correctly
- **User Management:** 100% unique user identification (consolidated users table)
- **Loan Processing:** < 2 minutes per transaction
- **Due Date Tracking:** 100% accuracy in due date calculations
- **Overdue Detection:** 100% accuracy (based on due_date comparison)
- **Audit Logging:** 100% coverage of user operations
- **CSV Export Generation:** < 10 seconds for any export
- **Report Generation:** < 5 seconds for any report
- **System Uptime:** 99.9%

---

## 🔄 System Changes Summary

### **Removed Features:**
- ❌ Separate Members table (consolidated into Users table)
- ❌ MemberUI, MemberController, MemberService, MemberDao components
- ❌ MemberStatus enum

### **Added Features:**
- ✅ Due date tracking for all loans (required field)
- ✅ Comprehensive audit logging system
- ✅ CSV export functionality (Books and Overdue Loans)
- ✅ Session management (SessionManager)
- ✅ Enhanced loan operations (extend due date by days)

### **Modified Features:**
- 🔄 Loan entity: Added dueDate field, isOverdue(), getDaysUntilDue(), extendDueDate()
- 🔄 User entity: Added fullName, email, status fields (consolidated from Member)
- 🔄 Database schema: Added due_date column to loans table
- 🔄 All services: Integrated audit logging
- 🔄 Export controller: New component for CSV generation
