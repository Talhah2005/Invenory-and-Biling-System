# 🚀 FINAL SIMPLE INSTRUCTIONS - Copy and Paste These Commands

## Open Your Terminal (Where mvn --version worked)

Then copy and paste these commands **ONE BY ONE**:

---

### Command 1: Navigate to Project
```bash
cd "d:\Talha\SCD\SCD Project\inventory antigravity"
```

---

### Command 2: Clean Previous Build
```bash
mvn clean
```
**Wait for**: `BUILD SUCCESS`

---

### Command 3: Build Project (Takes 2-3 minutes first time)
```bash
mvn install -DskipTests
```
**Wait for**: `BUILD SUCCESS`

You'll see Maven downloading dependencies - this is normal!

---

### Command 4: Run the Application
```bash
mvn javafx:run
```

**A window will open** with your Inventory Management System!

---

## ✅ What You'll See

When successful:
1. Maven downloads JavaFX, MongoDB driver (first time only)
2. Compiles all 30+ Java files
3. Shows: `BUILD SUCCESS`
4. Opens a dark-themed window with 4 tabs
5. Loads 15 sample products automatically

---

## ❌ If You See Errors

### "No internet connection"
- Maven needs internet to download libraries
- Connect to internet and try again

### "JAVA_HOME not set"
- Run: `set JAVA_HOME=C:\Program Files\Java\jdk-20`
- Then try again

### "BUILD FAILURE"
- Take a screenshot
- Show me the error

---

## 🎯 All-in-One Command (If you prefer)

```bash
cd "d:\Talha\SCD\SCD Project\inventory antigravity" && mvn clean install -DskipTests && mvn javafx:run
```

This does everything in one go!

---

**Ready?** Open your terminal and paste the commands! 🚀
