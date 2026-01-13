package com.inventory.thread;

import com.inventory.service.InventoryManager;

/**
 * Stock Update Thread - extends Thread
 * Demonstrates MULTITHREADING with start(), stop(), and sleep()
 * Periodically refreshes stock data from database
 */
public class StockUpdateThread extends Thread {
    private final InventoryManager inventoryManager;
    private volatile boolean running; // volatile for thread visibility
    private final long updateInterval; // in milliseconds

    /**
     * Constructor
     * 
     * @param inventoryManager Inventory manager instance
     * @param updateInterval   Update interval in milliseconds
     */
    public StockUpdateThread(InventoryManager inventoryManager, long updateInterval) {
        super("StockUpdateThread");
        this.inventoryManager = inventoryManager;
        this.updateInterval = updateInterval;
        this.running = false;
    }

    /**
     * Starts the thread
     * Demonstrates MULTITHREADING - start() method
     */
    @Override
    public void start() {
        running = true;
        super.start();
        System.out.println("Stock Update Thread started");
    }

    /**
     * Stops the thread gracefully
     * Demonstrates MULTITHREADING - stop() method (graceful version)
     */
    public void stopThread() {
        running = false;
        System.out.println("Stock Update Thread stopping...");
    }

    /**
     * Thread run method
     * Demonstrates MULTITHREADING - sleep() method
     */
    @Override
    public void run() {
        while (running) {
            try {
                // Refresh inventory cache from database
                System.out.println("[Stock Update] Refreshing inventory data...");
                inventoryManager.refreshCache();
                System.out.println("[Stock Update] Inventory refreshed successfully");

                // Sleep for the specified interval
                // Demonstrates MULTITHREADING - sleep()
                Thread.sleep(updateInterval);

            } catch (InterruptedException e) {
                System.out.println("[Stock Update] Thread interrupted");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("[Stock Update] Error: " + e.getMessage());
            }
        }

        System.out.println("Stock Update Thread stopped");
    }

    /**
     * Checks if the thread is running
     * 
     * @return true if running
     */
    public boolean isRunning() {
        return running;
    }
}
