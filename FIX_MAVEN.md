# 🔧 FIXING MAVEN INSTALLATION - STEP BY STEP

I can see you downloaded Maven to the Downloads folder. Let's fix the installation properly!

## ❌ Current Problem
Maven files are in: `C:\Users\Muhammad Samee\Downloads\apache-maven-3.9.11\bin`
But Windows doesn't know where to find Maven because it's not in the PATH.

---

## ✅ SOLUTION - Follow These Exact Steps:

### STEP 1: Move Maven to the Correct Location

1. **Open File Explorer**
2. Navigate to: `C:\Users\Muhammad Samee\Downloads\apache-maven-3.9.11`
3. **Cut** the entire `apache-maven-3.9.11` folder (Ctrl+X)
4. Navigate to: `C:\Program Files\`
5. Create a new folder called `Apache` (if it doesn't exist)
6. Open the `Apache` folder
7. **Paste** the maven folder here (Ctrl+V)

**Final location should be**: `C:\Program Files\Apache\apache-maven-3.9.11`

---

### STEP 2: Add Maven to System PATH

#### Method A: Using GUI (Easier)

1. **Press** `Windows Key + R`
2. **Type**: `sysdm.cpl` and press Enter
3. Click the **"Advanced"** tab
4. Click **"Environment Variables"** button at the bottom
5. Under **"System variables"** (bottom section):
   
   **First, add MAVEN_HOME:**
   - Click **"New"**
   - Variable name: `MAVEN_HOME`
   - Variable value: `C:\Program Files\Apache\apache-maven-3.9.11`
   - Click **"OK"**
   
   **Then, add to PATH:**
   - Find and select **"Path"** in System variables
   - Click **"Edit"**
   - Click **"New"**
   - Add: `%MAVEN_HOME%\bin`
   - Click **"OK"**
   - Click **"OK"** on all windows

6. **IMPORTANT**: Close ALL your terminals/PowerShell windows
7. Open a **NEW** terminal

---

#### Method B: Using PowerShell (Quick)

1. **Open PowerShell as Administrator** (Right-click → Run as Administrator)
2. Run these commands ONE BY ONE:

```powershell
# Set MAVEN_HOME
[System.Environment]::SetEnvironmentVariable('MAVEN_HOME', 'C:\Program Files\Apache\apache-maven-3.9.11', 'Machine')

# Get current PATH
$currentPath = [System.Environment]::GetEnvironmentVariable('Path', 'Machine')

# Add Maven to PATH
$newPath = $currentPath + ';%MAVEN_HOME%\bin'
[System.Environment]::SetEnvironmentVariable('Path', $newPath, 'Machine')

Write-Host "Maven environment variables set successfully!" -ForegroundColor Green
```

3. **Close PowerShell**
4. Open a **NEW** terminal

---

### STEP 3: Verify Installation

1. **Open a NEW terminal** (PowerShell or CMD)
2. Run:
```bash
mvn --version
```

**✅ You should see**:
```
Apache Maven 3.9.11
Maven home: C:\Program Files\Apache\apache-maven-3.9.11
Java version: 20.x.x
```

---

## 🚨 If It Still Doesn't Work

### Quick Fix: Use Full Path Temporarily

Instead of just typing `mvn`, use the full path:

```bash
cd "d:\Talha\SCD\SCD Project\inventory antigravity"

"C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd" clean install

"C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd" javafx:run
```

---

## 📋 Checklist

- [ ] Maven folder moved to `C:\Program Files\Apache\apache-maven-3.9.11`
- [ ] MAVEN_HOME environment variable created
- [ ] Maven bin added to PATH
- [ ] All terminals closed and reopened
- [ ] `mvn --version` works in new terminal

---

## 🎯 After Maven Works

Once `mvn --version` works, you can build and run the project:

```bash
cd "d:\Talha\SCD\SCD Project\inventory antigravity"
mvn clean install
mvn javafx:run
```

---

## ⚡ Alternative: Use the Batch File

I created a batch file that can help. Edit this file:

**File**: `d:\Talha\SCD\SCD Project\inventory antigravity\run-with-full-path.bat`

```batch
@echo off
set MAVEN_PATH=C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd

echo Building project...
"%MAVEN_PATH%" clean install

echo Running application...
"%MAVEN_PATH%" javafx:run

pause
```

Then just double-click this file to run!

---

**Need more help?** Let me know which step is giving you trouble!
