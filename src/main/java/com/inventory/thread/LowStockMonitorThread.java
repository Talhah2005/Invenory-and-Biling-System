package com.inventory.thread;

import com.inventory.model.Product;
import com.inventory.service.StockMonitor;

import java.util.List;

/**
 * Low Stock Monitor Thread - extends Thread
 * Demonstrates MULTITHREADING with continuous monitoring
 * Monitors stock levels and alerts when stock is low
 */
public class LowStockMonitorThread extends Thread {
    private final StockMonitor stockMonitor;
    private volatile boolean running;
    private final long monitorInterval; // in milliseconds

    /**
     * Constructor
     * 
     * @param stockMonitor    Stock monitor instance
     * @param monitorInterval Monitoring interval in milliseconds
     */
    public LowStockMonitorThread(StockMonitor stockMonitor, long monitorInterval) {
        super("LowStockMonitorThread");
        this.stockMonitor = stockMonitor;
        this.monitorInterval = monitorInterval;
        this.running = false;
    }

    /**
     * Starts the monitoring thread
     * Demonstrates MULTITHREADING - start()
     */
    @Override
    public void start() {
        running = true;
        super.start();
        System.out.println("Low Stock Monitor Thread started");
    }

    /**
     * Stops the monitoring thread
     * Demonstrates MULTITHREADING - graceful stop
     */
    public void stopMonitoring() {
        running = false;
        System.out.println("Low Stock Monitor Thread stopping...");
    }

    /**
     * Thread run method
     * Demonstrates MULTITHREADING - sleep() and continuous monitoring
     */
    @Override
    public void run() {
        while (running) {
            try {
                // Check for stock alerts
                List<Product> lowStockProducts = stockMonitor.checkLowStock();
                List<Product> outOfStockProducts = stockMonitor.getOutOfStockProducts();

                if (!outOfStockProducts.isEmpty()) {
                    System.out.println("\n⚠️  ALERT: " + outOfStockProducts.size() + " product(s) OUT OF STOCK!");
                    for (Product product : outOfStockProducts) {
                        System.out.println("   - " + product.getName() + " (ID: " + product.getProductId() + ")");
                    }
                }

                if (!lowStockProducts.isEmpty()) {
                    int lowCount = lowStockProducts.size() - outOfStockProducts.size();
                    if (lowCount > 0) {
                        System.out.println("\n⚠️  WARNING: " + lowCount + " product(s) have LOW STOCK!");
                        for (Product product : lowStockProducts) {
                            if (!product.isOutOfStock()) {
                                System.out.println("   - " + product.getName() +
                                        " (Stock: " + product.getStock() + ")");
                            }
                        }
                    }
                }

                // Sleep for the monitoring interval
                // Demonstrates MULTITHREADING - sleep()
                Thread.sleep(monitorInterval);

            } catch (InterruptedException e) {
                System.out.println("[Low Stock Monitor] Thread interrupted");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("[Low Stock Monitor] Error: " + e.getMessage());
            }
        }

        System.out.println("Low Stock Monitor Thread stopped");
    }

    /**
     * Checks if the thread is running
     * 
     * @return true if running
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Triggers an immediate stock check
     */
    public void checkNow() {
        if (running) {
            this.interrupt(); // Wake up the thread immediately
        }
    }
}
