# Requirements to Run `javac -d bin -sourcepath src src\App.java`

## 🆕 New Feature: Audit Logging

The application now includes comprehensive audit logging that tracks all user operations:
- All actions are logged to `logs/audit.log`
- Includes timestamps, usernames, roles, and operation details
- See `docs/AUDIT_LOGGING.md` for full documentation
- Test with: `java -cp bin util.AuditLoggerTest`

## ✅ Essential Requirements

### 1. **JDK (Java Development Kit) Installed**
   - **NOT JRE** - you need the full JDK which includes `javac`
   - Minimum: **JDK 8** (as specified in your `pom.xml`)
   - Recommended: JDK 8, 11, or 17

### 2. **Java in System PATH**
   ```cmd
   # Verify installation
   javac -version
   # Should output: javac 1.8.0_xxx (or higher)
   
   java -version
   # Should output: java version "1.8.0_xxx" (or higher)
   ```

### 3. **Correct Directory Structure**
   Your project must have this structure:
   ```
   Reservas/
   ├── src/
   │   ├── App.java
   │   ├── config/
   │   ├── model/
   │   ├── repository/
   │   ├── service/
   │   ├── ui/
   │   └── util/
   └── bin/  ← Will be created automatically
   ```

### 4. **Create `bin` directory** (Optional - `javac` creates it)
   ```cmd
   mkdir bin
   ```

### 5. **Run from Project Root**
   ```cmd
   # Must be in: c:\Users\Esteban\Documents\Riwi\Java\Week5\Reservas
   cd c:\Users\Esteban\Documents\Riwi\Java\Week5\Reservas
   
   # Then compile
   javac -d bin -sourcepath src src\App.java
   ```

## 🚫 Common Issues & Solutions

| Problem | Cause | Solution |
|---------|-------|----------|
| `'javac' is not recognized` | JDK not installed or not in PATH | Install JDK and add to PATH |
| `cannot find symbol` | Wrong directory | Run from project root |
| `package does not exist` | Wrong source path | Ensure `-sourcepath src` is specified |
| `error: invalid flag` | Using Java 7 or lower | Upgrade to JDK 8+ |

## 🔧 Quick Setup Check

Run this command to verify everything:

```cmd
cd c:\Users\Esteban\Documents\Riwi\Java\Week5\Reservas
javac -version && dir src\App.java
```

**Expected output:**
```
javac 1.8.0_xxx
 Directory of c:\Users\Esteban\Documents\Riwi\Java\Week5\Reservas\src
App.java
```

## 📋 Step-by-Step First Run

```cmd
# 1. Navigate to project root
cd c:\Users\Esteban\Documents\Riwi\Java\Week5\Reservas

# 2. Verify JDK
javac -version

# 3. Create bin directory (if needed)
mkdir bin

# 4. Compile
javac -d bin -sourcepath src src\App.java

javac -d bin -cp "lib\mysql-connector-j-9.4.0\mysql-connector-j-9.4.0.jar" src\App.java src\config\*.java src\controller\*.java src\dao\*.java src\dao\impl\*.java src\model\*.java src\service\*.java src\ui\*.java src\util\*.java src\util\exception\*.java

javac -d bin -sourcepath src -cp "lib\mysql-connector-j-9.4.0\mysql-connector-j-9.4.0.jar" src\App.java
javac -d bin -sourcepath src -cp "lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar" src/App.java


# 5. Run
java -cp bin App
java -cp "bin;lib\mysql-connector-j-9.4.0\mysql-connector-j-9.4.0.jar" App
java -cp "bin:lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar" App
```

## ✨ Minimum Requirements Summary

**What you need:**
- ✅ JDK 8+ installed
- ✅ `javac` in PATH
- ✅ Run from project root directory
- ✅ `src/` folder exists with `App.java`

---

## 📦 Command Breakdown

```cmd
javac -d bin -sourcepath src src\App.java
```

| Flag | Meaning | Purpose |
|------|---------|---------|
| `javac` | Java compiler | Compiles `.java` files to `.class` files |
| `-d bin` | **destination** directory | Output compiled `.class` files to `bin` folder |
| `-sourcepath src` | **source** path | Tell compiler where to find source files |
| `src/App.java` | Entry point | The file to compile |

### Why Does It Compile Everything?

When `javac` compiles `App.java`, it:

1. **Reads the imports** in `App.java`
2. **Looks for these classes** in the `-sourcepath` directory (`src`)
3. **Automatically compiles them** if they haven't been compiled or are outdated
4. **Recursively compiles dependencies** - follows the entire dependency tree

**Result**: All classes get compiled automatically! 🎯

ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '123';
FLUSH PRIVILEGES;
EXIT;