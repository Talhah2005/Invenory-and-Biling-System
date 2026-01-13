package com.inventory.util;

import com.inventory.database.UserRepository;
import com.inventory.exception.DatabaseException;
import com.inventory.model.*;
import com.inventory.service.InventoryManager;

import java.time.LocalDate;

/**
 * Sample Data Initializer
 * Populates the database with sample products for testing
 */
public class SampleDataInitializer {

        /**
         * Initializes sample data in the inventory
         * 
         * @param inventoryManager Inventory manager instance
         */
        public static void initializeSampleData(InventoryManager inventoryManager) {
                System.out.println("Initializing sample data...");

                try {
                        // Initialize Admin User
                        initializeAdminUser();

                        // Check if data already exists
                        if (inventoryManager.getProductCount() > 0) {
                                System.out.println("Sample data already exists. Skipping initialization.");
                                return;
                        }

                        // Grocery Products
                        addGroceryProduct(inventoryManager, "GR001", "Fresh Milk", 3.99, 50,
                                        LocalDate.now().plusDays(7), 1.0, "Dairy Farm");

                        addGroceryProduct(inventoryManager, "GR002", "Whole Wheat Bread", 2.49, 30,
                                        LocalDate.now().plusDays(5), 0.5, "Baker's Best");

                        addGroceryProduct(inventoryManager, "GR003", "Organic Eggs (12)", 5.99, 40,
                                        LocalDate.now().plusDays(14), 0.7, "Farm Fresh");

                        addGroceryProduct(inventoryManager, "GR004", "Basmati Rice 5kg", 12.99, 25,
                                        LocalDate.now().plusDays(365), 5.0, "Golden Harvest");

                        addGroceryProduct(inventoryManager, "GR005", "Olive Oil 1L", 8.99, 15,
                                        LocalDate.now().plusDays(180), 1.0, "Mediterranean");

                        // Clothing Products
                        addClothProduct(inventoryManager, "CL001", "Cotton T-Shirt", 19.99, 60,
                                        "L", "Blue", "100% Cotton", "StyleCo");

                        addClothProduct(inventoryManager, "CL002", "Denim Jeans", 49.99, 35,
                                        "32", "Dark Blue", "Denim", "FashionHub");

                        addClothProduct(inventoryManager, "CL003", "Winter Jacket", 89.99, 20,
                                        "M", "Black", "Polyester", "WarmWear");

                        addClothProduct(inventoryManager, "CL004", "Sports Shoes", 69.99, 45,
                                        "10", "White", "Synthetic", "RunFast");

                        addClothProduct(inventoryManager, "CL005", "Formal Shirt", 34.99, 8,
                                        "L", "White", "Cotton Blend", "Executive");

                        // Electronics Products
                        addElectronicsProduct(inventoryManager, "EL001", "Wireless Mouse", 24.99, 55,
                                        24, "TechGear", "WM-2000", 5.0);

                        addElectronicsProduct(inventoryManager, "EL002", "USB-C Cable 2m", 12.99, 100,
                                        12, "ConnectPro", "UC-200", 0.0);

                        addElectronicsProduct(inventoryManager, "EL003", "Bluetooth Speaker", 79.99, 30,
                                        24, "SoundWave", "BS-500", 15.0);

                        addElectronicsProduct(inventoryManager, "EL004", "LED Desk Lamp", 34.99, 4,
                                        18, "BrightLight", "DL-100", 12.0);

                        addElectronicsProduct(inventoryManager, "EL005", "Power Bank 20000mAh", 49.99, 25,
                                        24, "ChargeMax", "PB-20K", 0.0);

                        System.out.println("Sample data initialized successfully!");
                        System.out.println("Total products: " + inventoryManager.getProductCount());

                } catch (Exception e) {
                        System.err.println("Failed to initialize sample data: " + e.getMessage());
                        e.printStackTrace();
                }
        }

        private static void addGroceryProduct(InventoryManager manager, String id, String name,
                        double price, int stock, LocalDate expiryDate,
                        double weight, String manufacturer) throws DatabaseException {
                GroceryProduct product = new GroceryProduct(
                                id, name, price, stock,
                                "High quality " + name.toLowerCase(),
                                "None",
                                expiryDate, weight, manufacturer);
                manager.addProduct(product);
                System.out.println("Added: " + name);
        }

        private static void addClothProduct(InventoryManager manager, String id, String name,
                        double price, int stock, String size, String color,
                        String material, String brand) throws DatabaseException {
                ClothProduct product = new ClothProduct(
                                id, name, price, stock,
                                "Premium " + name.toLowerCase(),
                                "None",
                                size, color, material, brand);
                manager.addProduct(product);
                System.out.println("Added: " + name);
        }

        private static void initializeAdminUser() {
                UserRepository userRepo = new UserRepository();
                if (userRepo.getUserCount() == 0) {
                        System.out.println("Creating initial admin user...");
                        User admin = new User("InventoryAdmin@gmail.com", "admin@123");
                        userRepo.save(admin);
                        System.out.println("Admin user created successfully.");
                }
        }

        private static void addElectronicsProduct(InventoryManager manager, String id, String name,
                        double price, int stock, int warranty,
                        String brand, String model, double powerRating) throws DatabaseException {
                ElectronicsProduct product = new ElectronicsProduct(
                                id, name, price, stock,
                                "Latest " + name.toLowerCase(),
                                "None",
                                warranty, brand, model, powerRating);
                manager.addProduct(product);
                System.out.println("Added: " + name);
        }
}
