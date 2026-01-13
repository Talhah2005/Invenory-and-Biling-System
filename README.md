# Inventory & Billing Management System

A comprehensive Mini POS System built with Java, JavaFX, and MongoDB Atlas that demonstrates core Object-Oriented Programming concepts.

## 🎯 Project Overview

This system streamlines inventory management and billing for retail businesses, enabling users to manage products, generate bills, and track inventory in real-time.

## ✨ Key Features

- **Product Management**: Add, update, and remove products with categorization (Grocery, Clothing, Electronics)
- **Bill Generation**: Create and print customer bills with detailed itemization
- **Inventory Tracking**: Real-time stock level monitoring with low-stock alerts
- **Dashboard**: Visual overview of inventory status and statistics

## 🔧 Technical Concepts Implemented

### 1. **Inheritance**
- Base `Product` class extended by `GroceryProduct`, `ClothProduct`, and `ElectronicsProduct`
- Demonstrates polymorphism and code reusability

### 2. **Multithreading**
- `StockUpdateThread`: Automatic stock synchronization
- `BillProcessingThread`: Asynchronous bill processing
- `LowStockMonitorThread`: Background stock monitoring
- Implements `start()`, `stop()`, and `sleep()` methods

### 3. **Synchronization**
- Thread-safe stock updates using `synchronized` methods
- `ReentrantLock` for critical sections
- Prevents race conditions in concurrent operations

### 4. **Generics**
- `List<Product>` for flexible product management
- Generic repository pattern `<T extends Product>`
- Type-safe collections throughout

### 5. **Exception Handling**
- Custom exceptions: `InsufficientStockException`, `InvalidQuantityException`, etc.
- Comprehensive try-catch blocks
- User-friendly error messages

### 6. **GUI (JavaFX)**
- Modern, responsive interface with FXML
- Custom CSS styling with gradients and animations
- Real-time data updates

### 7. **Unit Testing**
- JUnit 5 test suite
- Tests for price calculation, inventory operations, and thread safety

## 🗄️ Database

**MongoDB Atlas** cloud database for persistent storage
- Products collection
- Bills collection
- Real-time data synchronization

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- MongoDB Community Server (Local)
- MongoDB Compass (Optional, for GUI)

## 🚀 Getting Started

### 1. Clone/Setup Project
```bash
cd "d:\Talha\SCD\SCD Project\inventory antigravity"
```

### 2. Configure Database
Create a file `src/main/resources/config.properties`:
```properties
mongodb.password=YOUR_DATABASE_PASSWORD
```

### 3. Build Project
```bash
mvn clean install
```

### 4. Run Application
```bash
mvn javafx:run
```

### 5. Run Tests
```bash
mvn test
```

## 📁 Project Structure

```
inventory-management-system/
├── src/main/java/com/inventory/
│   ├── model/              # Product classes (Inheritance)
│   ├── database/           # MongoDB integration
│   ├── service/            # Business logic (Synchronization)
│   ├── thread/             # Multithreading implementations
│   ├── exception/          # Custom exceptions
│   ├── gui/                # JavaFX controllers
│   └── util/               # Utility classes
├── src/main/resources/
│   ├── fxml/               # UI layouts
│   ├── css/                # Stylesheets
│   └── config.properties   # Configuration
└── src/test/java/          # JUnit tests
```

## 🎨 GUI Features

- **Dashboard**: Overview with charts and statistics
- **Product Management**: CRUD operations with validation
- **Billing Interface**: Real-time bill calculation
- **Inventory View**: Color-coded stock levels

## 👥 Group Members

- [Your Name]
- [Group Member Names]

## 📝 License

Academic project for Software Construction & Development course.

## 🙏 Acknowledgments

Sir Syed University of Engineering & Technology  
Software Engineering Department
