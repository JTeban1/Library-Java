# Testing Guide - Library Management System

## 📋 Overview

This guide explains how to compile and run the integration tests for the Library Management System. The test suite validates the complete flow from Controller → Service → DAO → Database using real database operations.

---

## 🧪 Test Structure

```
tests/
├── config/
│   └── TestDatabaseConfig.java          # Test database setup & management
└── integration/
    └── BookManagementIntegrationTest.java # Integration test for Book Management
```

### **Current Tests**
- ✅ **Test 1: Complete Book Creation Flow** - Creates a book through the controller and verifies persistence in the database

---

## 🔧 Prerequisites

### 1. **JDK 8 or Higher**
```bash
java -version
javac -version
```

### 2. **MySQL JDBC Driver**
Located in: `lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar`

### 3. **JUnit 5 (Jupiter)**
All required JARs are in: `lib/junit/lib/junit5/`
- `junit-jupiter-api-5.10.0.jar`
- `junit-jupiter-engine-5.10.0.jar`
- `junit-platform-console-standalone-1.10.0.jar`
- `junit-platform-commons-1.10.0.jar`
- `apiguardian-api-1.1.2.jar`
- `opentest4j-1.3.0.jar`

### 4. **Test Database Configuration**
The tests use a separate test database to avoid affecting production data. Configuration is externalized in `tests/config/test-database.properties`:

```properties
test.db.url=jdbc:mysql://168.119.183.3:3307/library_db_test
test.db.username=root
test.db.password=g0tIFJEQsKHm5$34Pxu1
test.db.driver=com.mysql.cj.jdbc.Driver
mysql.url=jdbc:mysql://168.119.183.3:3307/mysql
```

> 💡 **Tip:** To use a different test database, edit `tests/config/test-database.properties` - no code changes needed!

---

## 🚀 Quick Start

### **Option 1: Using the Shell Script (Recommended)**

```bash
# Make the script executable (first time only)
chmod +x run_integration_tests.sh

# Run the tests
./run_integration_tests.sh
```

The script automatically handles everything: copies properties file, compiles tests, and runs them.

### **Option 2: Manual Commands**

#### **Step 1: Copy Properties File**

```bash
# Copy configuration to classpath
mkdir -p bin/config
cp tests/config/test-database.properties bin/config/
```

#### **Step 2: Compile the Tests**

```bash
javac -d bin \
  -cp "bin:lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar:lib/junit/lib/junit5/junit-jupiter-api-5.10.0.jar:lib/junit/lib/junit5/junit-jupiter-engine-5.10.0.jar:lib/junit/lib/junit5/junit-platform-commons-1.10.0.jar:lib/junit/lib/junit5/apiguardian-api-1.1.2.jar:lib/junit/lib/junit5/opentest4j-1.3.0.jar" \
  tests/config/TestDatabaseConfig.java \
  tests/integration/BookManagementIntegrationTest.java
```

#### **Step 3: Run the Tests**

```bash
java -Dtest.mode=true \
  -jar lib/junit/lib/junit5/junit-platform-console-standalone-1.10.0.jar \
  --class-path bin:lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar \
  --scan-class-path
```

> 📝 **Note:** Configuration is loaded from `test-database.properties` automatically - no command-line parameters needed!

---

## ✅ Expected Output

### **Successful Test Run**

```
==================================================
BOOK MANAGEMENT - INTEGRATION TESTS
==================================================

✓ Test database 'library_db_test' created/verified
✓ Test database schema created
✓ Test environment ready

✓ Test database cleaned
TEST 1: Book Creation Flow
------------------------------
Creating book:
  Title: Clean Code
  Author: Robert C. Martin
  ISBN: 978-0132350884
  Publisher: Prentice Hall
  Year: 2008
  Genre: Programming

Executing: bookController.createBook()...
Creation result: true

✓ Book creation returned true

Verifying persistence in database...
Books in database: 1
✓ Found exactly 1 book

Verifying saved book details:
  ID: 1
  Title: Clean Code
  Author: Robert C. Martin
  ISBN: 978-0132350884
  Publisher: Prentice Hall
  Year: 2008
  Genre: Programming
  Status: AVAILABLE

✓ ALL ASSERTIONS PASSED!
✓ Book was successfully created and persisted
✓ All fields match expected values
✓ Integration test SUCCESSFUL

==================================================
Tests Complete - Cleaning up
==================================================

╷
├─ JUnit Jupiter ✔
│  └─ BookManagementIntegrationTest ✔
│     └─ Test 1: Complete book creation flow ✔

Test run finished after 9655 ms
[         1 tests found           ]
[         0 tests skipped         ]
[         1 tests started         ]
[         0 tests aborted         ]
[         1 tests successful      ]
[         0 tests failed          ]
```

---

## 🔍 What the Test Does

### **Test 1: Complete Book Creation Flow**

1. **Setup Phase** (`@BeforeAll`)
   - Configures system to use test database
   - Creates test database if it doesn't exist
   - Sets up database schema (books, users, loans tables)
   - Initializes real components: DAO → Service → Controller

2. **Clean Phase** (`@BeforeEach`)
   - Truncates all tables to ensure clean state
   - Resets foreign key checks

3. **Test Execution**
   - Creates a Book object with test data
   - Calls `bookController.createBook(book)`
   - Verifies the method returns `true` (success)

4. **Verification Phase**
   - Queries database using `bookController.listAllBooks()`
   - Verifies exactly 1 book was created
   - Validates all book fields match expected values:
     - Title: "Clean Code"
     - Author: "Robert C. Martin"
     - ISBN: "978-0132350884"
     - Publisher: "Prentice Hall"
     - Year: 2008
     - Genre: "Programming"
     - Status: AVAILABLE

5. **Cleanup Phase** (`@AfterAll`)
   - Closes database connections
   - Prints cleanup message

---

## 🛠️ Troubleshooting

### **Issue: Compilation Errors**

**Problem:** `cannot find symbol` errors

**Solution:**
```bash
# Ensure all source files are compiled first
javac -d bin -cp "lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar" src/**/*.java src/**/**/*.java src/**/**/**/*.java
```

### **Issue: Test Database Connection Failed**

**Problem:** Cannot connect to test database

**Solution:**
1. Verify network connectivity to 168.119.183.3:3307
2. Check MySQL server is running
3. Verify credentials are correct
4. Ensure firewall allows outbound connections to port 3307

### **Issue: Duplicate Key Error**

**Problem:** "Duplicate entry for key 'books.isbn'"

**Solution:**
```bash
# Manually clean the test database
mysql -h168.119.183.3 -P3307 -uroot -p'g0tIFJEQsKHm5$34Pxu1' \
  -e "TRUNCATE TABLE library_db_test.books;"
```

### **Issue: Schema Not Found**

**Problem:** "Unknown column 'availability_status'"

**Solution:**
The test database schema might be outdated. Drop and recreate:
```bash
mysql -h168.119.183.3 -P3307 -uroot -p'g0tIFJEQsKHm5$34Pxu1' \
  -e "DROP DATABASE IF EXISTS library_db_test;"
```
Then run the tests again - the schema will be recreated automatically.

---

## 📊 Test Coverage

### **Current Coverage**
- ✅ Book Creation Flow (Controller → Service → DAO → Database)
- ✅ Database Persistence Verification
- ✅ Field Validation
- ✅ Status Enum Handling

### **Future Test Additions** (Optional)
- Book Search Flow (by title, author, genre, ISBN)
- Book Update Flow
- Book Deletion Flow
- Duplicate ISBN Rejection
- Input Validation (empty fields, invalid data)
- Available Books Filtering

---

## 🏗️ Test Architecture

### **Integration Testing Approach**
The tests use **real components** (no mocks) to test the complete system flow:

```
Test → BookController → BookService → JdbcBookDao → MySQL Database
  ↓         ↓               ↓              ↓              ↓
Real    Real          Real           Real          Real Test DB
```

### **Why Integration Tests?**
- ✅ Tests actual system behavior
- ✅ Catches database schema issues
- ✅ Validates SQL queries
- ✅ Verifies transaction handling
- ✅ Ensures component integration works
- ✅ No mocking complexity

---

## 📝 Test Configuration

### **Configuration Files**

#### **1. test-database.properties**
Located in: `tests/config/test-database.properties`

```properties
# Test database connection (separate from production)
test.db.url
test.db.username
test.db.password
test.db.driver=com.mysql.cj.jdbc.Driver

# MySQL system database (for creating test DB)
```

**Benefits of externalized configuration:**
- ✅ No hardcoded credentials in source code
- ✅ Easy to change test database without recompiling
- ✅ Different developers can use different test databases
- ✅ Sensitive credentials kept in properties file (add to `.gitignore`)

#### **2. TestDatabaseConfig.java**
Located in: `tests/config/TestDatabaseConfig.java`

**Key Methods:**
- `loadConfiguration()` - Loads settings from properties file
- `useTestDatabase()` - Switches system to test mode
- `createTestDatabase()` - Creates test database if not exists
- `setupSchema()` - Creates tables (books, users, loans)
- `cleanDatabase()` - Truncates all tables between tests
- `dropTestDatabase()` - Removes test database (cleanup)

### **How Configuration is Loaded**
```java
// Configuration loaded automatically on class initialization
static {
    loadConfiguration();  // Reads test-database.properties
}

// System properties set programmatically
System.setProperty("test.mode", "true");
System.setProperty("db.url", TEST_DB_URL);      // From properties file
System.setProperty("db.username", TEST_DB_USER); // From properties file
System.setProperty("db.password", TEST_DB_PASSWORD); // From properties file
```

---

## 🎯 Best Practices

1. **Always run tests on a separate test database**
   - Never use production database for testing
   - Test database is automatically cleaned between tests

2. **Run tests before committing code**
   - Ensures changes don't break existing functionality
   - Validates new features work as expected

3. **Check test output carefully**
   - Green checkmark ✔ = Test passed
   - Red X ✘ = Test failed (check error details)

4. **Keep tests independent**
   - Each test should work standalone
   - Use `@BeforeEach` to ensure clean state

5. **Test realistic scenarios**
   - Use real-world data (book ISBNs, dates, etc.)
   - Validate both success and failure cases

---

## 📚 Additional Resources

- **JUnit 5 Documentation:** https://junit.org/junit5/docs/current/user-guide/
- **MySQL JDBC Driver:** https://dev.mysql.com/doc/connector-j/en/
- **Project Documentation:**
  - `docs/CLASS_DIAGRAM.md` - System architecture
  - `docs/USE_CASES.md` - Feature specifications
  - `docs/HOW_TO_RUN.md` - Application setup

---

## ✨ Summary

**To run tests:**
```bash
./run_integration_tests.sh
```

**Expected result:**
- ✅ 1 test found
- ✅ 1 test successful
- ✅ 0 tests failed

Happy Testing! 🚀
