package com.inventory.service;

import com.inventory.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Stock Monitor service for tracking stock levels.
 * Used by monitoring threads.
 */
public class StockMonitor {
    private final InventoryManager inventoryManager;
    private final int lowStockThreshold;
    private final int criticalStockThreshold;

    /**
     * Constructor
     * 
     * @param inventoryManager Inventory manager instance
     */
    public StockMonitor(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        this.lowStockThreshold = 10;
        this.criticalStockThreshold = 5;
    }

    /**
     * Constructor with custom thresholds
     * 
     * @param inventoryManager       Inventory manager instance
     * @param lowStockThreshold      Low stock threshold
     * @param criticalStockThreshold Critical stock threshold
     */
    public StockMonitor(InventoryManager inventoryManager, int lowStockThreshold, int criticalStockThreshold) {
        this.inventoryManager = inventoryManager;
        this.lowStockThreshold = lowStockThreshold;
        this.criticalStockThreshold = criticalStockThreshold;
    }

    /**
     * Checks for low stock products
     * 
     * @return List of low stock products
     */
    public List<Product> checkLowStock() {
        return inventoryManager.getLowStockProducts(lowStockThreshold);
    }

    /**
     * Checks for critical stock products
     * 
     * @return List of critical stock products
     */
    public List<Product> checkCriticalStock() {
        return inventoryManager.getLowStockProducts(criticalStockThreshold);
    }

    /**
     * Gets out of stock products
     * 
     * @return List of out of stock products
     */
    public List<Product> getOutOfStockProducts() {
        return inventoryManager.getOutOfStockProducts();
    }

    /**
     * Generates a stock alert report
     * 
     * @return Stock alert report
     */
    public String generateStockAlertReport() {
        StringBuilder report = new StringBuilder();
        report.append("═══════════════════════════════════════\n");
        report.append("        STOCK ALERT REPORT\n");
        report.append("═══════════════════════════════════════\n\n");

        List<Product> outOfStock = getOutOfStockProducts();
        List<Product> criticalStock = checkCriticalStock();
        List<Product> lowStock = checkLowStock();

        if (!outOfStock.isEmpty()) {
            report.append("OUT OF STOCK (").append(outOfStock.size()).append("):\n");
            for (Product product : outOfStock) {
                report.append("  - ").append(product.getName())
                        .append(" (ID: ").append(product.getProductId()).append(")\n");
            }
            report.append("\n");
        }

        if (!criticalStock.isEmpty()) {
            report.append("CRITICAL STOCK (< ").append(criticalStockThreshold).append("):\n");
            for (Product product : criticalStock) {
                if (!product.isOutOfStock()) {
                    report.append("  - ").append(product.getName())
                            .append(" (Stock: ").append(product.getStock()).append(")\n");
                }
            }
            report.append("\n");
        }

        if (!lowStock.isEmpty()) {
            report.append("LOW STOCK (< ").append(lowStockThreshold).append("):\n");
            for (Product product : lowStock) {
                if (product.getStock() >= criticalStockThreshold) {
                    report.append("  - ").append(product.getName())
                            .append(" (Stock: ").append(product.getStock()).append(")\n");
                }
            }
            report.append("\n");
        }

        if (outOfStock.isEmpty() && criticalStock.isEmpty() && lowStock.isEmpty()) {
            report.append("All products have sufficient stock.\n");
        }

        report.append("═══════════════════════════════════════\n");
        return report.toString();
    }

    /**
     * Checks if there are any stock alerts
     * 
     * @return true if there are alerts
     */
    public boolean hasAlerts() {
        return !getOutOfStockProducts().isEmpty() || !checkLowStock().isEmpty();
    }

    // Getters
    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public int getCriticalStockThreshold() {
        return criticalStockThreshold;
    }
}
