# Setup Guide - Inventory & Billing Management System

## Prerequisites

1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`

2. **Apache Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **MongoDB Community Server & Compass**
   - Installed locally on your machine
   - Default port: 27017

## Step-by-Step Setup

Edit the file: `src/main/resources/config.properties`
Ensure the connection string is set to your local instance:

```properties
mongodb.connection.string=mongodb://localhost:27017
```

### 2. Build the Project

Open a terminal in the project directory and run:

```bash
mvn clean install
```

This will:
- Download all dependencies (JavaFX, MongoDB driver, JUnit)
- Compile all Java source files
- Run unit tests
- Package the application

### 3. Run the Application

```bash
mvn javafx:run
```

Or alternatively:

```bash
mvn clean javafx:run
```

### 4. First-Time Setup

When you run the application for the first time:

1. The system will connect to MongoDB Atlas
2. Sample data will be automatically loaded (15 products across 3 categories)
3. Background threads will start monitoring stock levels
4. The dashboard will display current inventory statistics

## Running Tests

To run all unit tests:

```bash
mvn test
```

To run a specific test class:

```bash
mvn test -Dtest=PriceCalculatorTest
```

## Project Structure

```
inventory antigravity/
├── src/
│   ├── main/
│   │   ├── java/com/inventory/
│   │   │   ├── model/          # Product classes (Inheritance)
│   │   │   ├── database/       # MongoDB integration
│   │   │   ├── service/        # Business logic (Synchronization)
│   │   │   ├── thread/         # Multithreading
│   │   │   ├── exception/      # Custom exceptions
│   │   │   ├── gui/            # JavaFX GUI
│   │   │   └── util/           # Utilities
│   │   └── resources/
│   │       ├── css/            # Stylesheets
│   │       └── config.properties
│   └── test/java/              # JUnit tests
├── pom.xml                     # Maven configuration
└── README.md
```

## Features Overview

### 1. Dashboard Tab
- View total products, inventory value, and low stock alerts
- Real-time system log
- Statistics cards with color-coded indicators

### 2. Products Tab
- Add new products (Grocery, Clothing, Electronics)
- View all products in a table
- Automatic categorization

### 3. Billing Tab
- Create new bills
- Add items to bill
- Process bills with animated processing
- Automatic stock deduction

### 4. Inventory Tab
- Generate stock status reports
- View out-of-stock items
- Low stock warnings
- Critical stock alerts

## Multithreading Features

The application runs three background threads:

1. **Stock Update Thread** (30-second interval)
   - Refreshes inventory data from database
   - Ensures data consistency

2. **Low Stock Monitor Thread** (60-second interval)
   - Monitors stock levels
   - Alerts for low/out-of-stock items

3. **Bill Processing Thread** (on-demand)
   - Animated bill processing
   - Asynchronous bill finalization

## Troubleshooting

### Database Connection Issues

If you see "Database Connection Failed":

1. Check your internet connection
2. Verify the MongoDB password in `config.properties`
3. Ensure MongoDB Atlas cluster is running
4. Check if your IP is whitelisted in MongoDB Atlas

### JavaFX Issues

If JavaFX doesn't load:

1. Ensure you're using JDK 17 or higher
2. Run `mvn clean install` again
3. Try: `mvn clean javafx:run`

### Build Errors

If Maven build fails:

1. Delete the `target` folder
2. Run `mvn clean`
3. Run `mvn install` again

## Adding Sample Data Manually

If sample data doesn't load automatically, you can trigger it from the code:

In `MainApp.java`, add this line in the `initializeServices()` method:

```java
SampleDataInitializer.initializeSampleData(inventoryManager);
```

## Keyboard Shortcuts

- **Ctrl+Tab**: Switch between tabs
- **Ctrl+R**: Refresh product table
- **Ctrl+N**: New bill
- **Ctrl+Q**: Quit application

## OOP Concepts Demonstrated

✅ **Inheritance**: Product → GroceryProduct, ClothProduct, ElectronicsProduct  
✅ **Multithreading**: StockUpdateThread, BillProcessingThread, LowStockMonitorThread  
✅ **Synchronization**: ReentrantLock, synchronized methods  
✅ **Generics**: List<Product>, List<BillItem>  
✅ **Exception Handling**: Custom exceptions with try-catch  
✅ **GUI**: JavaFX with modern styling  
✅ **Unit Testing**: JUnit 5 tests  
✅ **Database**: MongoDB Atlas integration  

## Support

For issues or questions:
1. Check the console output for error messages
2. Review the system log in the Dashboard tab
3. Verify all configuration settings

## Next Steps

1. Customize the sample data in `SampleDataInitializer.java`
2. Modify the GUI styling in `styles.css`
3. Add more product types by extending the `Product` class
4. Implement additional features like reports, analytics, etc.

---

**Developed for**: Sir Syed University of Engineering & Technology  
**Course**: Software Construction & Development  
**Project**: Inventory & Billing Management System (Mini POS)
