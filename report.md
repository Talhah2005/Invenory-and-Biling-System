# Project Report: Inventory & Billing Management System

## Overview
The **Inventory & Billing Management System** is a professional Mini POS (Point of Sale) application designed to manage product inventories, process bills, and monitor stock levels in real-time. It features a modern GUI and a robust backend integration with MongoDB.

---

## Technical Stack
This project is built using a modern Java stack, ensuring performance, scalability, and a premium user experience.

| Component | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Java | 17 (LTS) |
| **Frontend** | JavaFX | 21.0.1 |
| **Database** | MongoDB Local / Compass | 4.11.1 (Driver) |
| **Build Tool** | Apache Maven | 3.x |
| **PDF Engine** | OpenPDF | 1.3.30 |
| **Icon Pack** | Ikonli (FontAwesome) | 12.3.1 |

---

## Architecture: Frontend vs. Backend

### Frontend (JavaFX)
The frontend is built using **JavaFX**, providing a rich, interactive, and modern desktop experience.
- **FXML**: Used for designing the UI layout.
- **CSS**: Custom-styled for a premium "dark/light mode" aesthetics.
- **Controllers**: Handle user interactions and bridge the GUI with the service layer.

### Backend & Logic
While this is a desktop application, it follows a structured backend-service architecture:
- **Service Layer**: Contains business logic for inventory management and billing.
- **Multithreading**: Utilizes background threads for stock monitoring and bill processing (via `BillProcessingThread`).
- **Database (MongoDB)**: Acts as the persistent storage layer. All data is stored as BSON documents.
- **In-Memory Fallback**: Includes a mechanism to run with in-memory storage if MongoDB is disabled in `config.properties`.

---

## Key Packages & Dependencies
These are the primary libraries listed in the `pom.xml`:

1.  **`javafx-controls` / `javafx-fxml`**: Core components for the GUI.
2.  **`mongodb-driver-sync`**: Official MongoDB driver for database connectivity.
3.  **`openpdf`**: For generating professional PDF invoices and reports.
4.  **`ikonli-javafx`**: For high-quality vector icons (FontAwesome).
5.  **`junit-jupiter`**: Comprehensive testing framework for ensuring code quality.

---

## Database Setup (MongoDB Local)
Based on the project requirements and setup:
1.  **Download**: Use **MongoDB Community Server** and **MongoDB Compass** for visualization.
2.  **Installation**: Install the `.msi` package on Windows.
3.  **Connection**: The system is pre-configured to connect to its local instance (`mongodb://localhost:27017`).
4.  **Configuration**: If needed, adjust settings in `src/main/resources/config.properties`:
    ```properties
    mongodb.connection.string=mongodb://localhost:27017
    mongodb.enabled=true
    ```
5.  **Database Name**: The system defaults to `InventoryManagementSystem`.

---

## Conclusion
The system is fully modular, dividing concerns between the GUI, processing threads, and the MongoDB backend. It is ready for deployment as a standalone POS system.
