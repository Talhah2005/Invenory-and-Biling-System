# 🚀 STEP-BY-STEP GUIDE TO RUN YOUR PROJECT

## ⚠️ IMPORTANT: You need to complete these steps in order!

---

## STEP 1: Install Maven (Required!)

Your project needs Maven to run. Choose ONE option:

### Option A: Quick Install with Winget (Easiest)
1. Open **PowerShell as Administrator**
2. Run:
   ```powershell
   winget install Apache.Maven
   ```
3. **Close and reopen** your terminal
4. Verify: `mvn --version`

### Option B: Manual Install
1. Download from: https://maven.apache.org/download.cgi
2. Extract to: `C:\Program Files\Apache\maven`
3. Add to PATH (see MAVEN_INSTALL.md for details)
4. **Restart your terminal**
5. Verify: `mvn --version`

**✅ You should see**: `Apache Maven 3.x.x`

---

## STEP 2: Set Your MongoDB Password

1. Open this file in a text editor:
   ```
   src\main\resources\config.properties
   ```

2. Find line 4:
   ```properties
   mongodb.password=YOUR_PASSWORD_HERE
   ```

3. Replace `YOUR_PASSWORD_HERE` with your actual MongoDB Atlas password

4. Save the file

**Example**:
```properties
mongodb.password=MySecurePassword123
```

---

## STEP 3: Build the Project

1. Open terminal in project directory:
   ```bash
   cd "d:\Talha\SCD\SCD Project\inventory antigravity"
   ```

2. Build with Maven:
   ```bash
   mvn clean install
   ```

3. Wait for build to complete (first time takes 2-3 minutes to download dependencies)

**✅ You should see**: `BUILD SUCCESS`

---

## STEP 4: Run the Application

### Method 1: Using Maven (Recommended)
```bash
mvn javafx:run
```

### Method 2: Using the Batch Script
Double-click: `run.bat`

---

## 🎉 What to Expect

When the application starts:
1. A window will open with a dark theme
2. You'll see 4 tabs: Dashboard, Products, Billing, Inventory
3. Sample data (15 products) will load automatically
4. Background threads will start monitoring stock

---

## ❌ Common Issues & Solutions

### Issue 1: "mvn is not recognized"
**Solution**: Maven is not installed or not in PATH
- Install Maven (see STEP 1)
- Restart your terminal
- Try again

### Issue 2: "Database Connection Failed"
**Solution**: MongoDB password not set correctly
- Check `config.properties` (see STEP 2)
- Ensure password matches your MongoDB Atlas password
- Check your internet connection

### Issue 3: "BUILD FAILURE"
**Solution**: 
- Delete the `target` folder
- Run: `mvn clean install` again
- Check if JAVA_HOME is set correctly

### Issue 4: JavaFX errors
**Solution**:
- Ensure you're using JDK 17 or higher
- Run: `java --version` to check
- Maven will download JavaFX automatically

---

## 📝 Quick Commands Reference

```bash
# Navigate to project
cd "d:\Talha\SCD\SCD Project\inventory antigravity"

# Build project
mvn clean install

# Run application
mvn javafx:run

# Run tests only
mvn test

# Clean build (if errors)
mvn clean
```

---

## 🎯 Testing the Application

Once running:

### Test 1: View Dashboard
- Check the statistics cards
- View system log at the bottom

### Test 2: Add a Product
1. Go to **Products** tab
2. Click **➕ Add Product**
3. Fill in details
4. Click **Add**

### Test 3: Create a Bill
1. Go to **Billing** tab
2. Enter Product ID: `GR001`
3. Enter Quantity: `2`
4. Click **Add Item**
5. Click **💳 Process Bill**

### Test 4: Check Inventory
1. Go to **Inventory** tab
2. Click **Generate Report**
3. View stock alerts

---

## 📞 Need Help?

1. Check `MAVEN_INSTALL.md` for Maven installation details
2. Check `SETUP_GUIDE.md` for detailed setup
3. Check `README.md` for project overview
4. Check console output for error messages

---

## ✅ Checklist Before Running

- [ ] Maven installed (`mvn --version` works)
- [ ] MongoDB password set in `config.properties`
- [ ] Project built successfully (`mvn clean install`)
- [ ] Internet connection active (for MongoDB Atlas)

---

**Ready to run?** Execute: `mvn javafx:run`

Good luck! 🚀
