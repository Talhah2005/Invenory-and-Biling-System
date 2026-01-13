package com.inventory.thread;

import com.inventory.model.Bill;

/**
 * Bill Processing Thread - implements Runnable
 * Demonstrates MULTITHREADING with Runnable interface
 * Processes bills asynchronously with animations
 */
public class BillProcessingThread implements Runnable {
    private final Bill bill;
    private volatile boolean processing;
    private String status;

    /**
     * Constructor
     * 
     * @param bill Bill to process
     */
    public BillProcessingThread(Bill bill) {
        this.bill = bill;
        this.processing = false;
        this.status = "Pending";
    }

    /**
     * Run method - processes the bill with animation
     * Demonstrates MULTITHREADING - sleep() for animation
     */
    @Override
    public void run() {
        processing = true;

        try {
            // Step 1: Validating items
            status = "Validating items...";
            System.out.println("[Bill Processing] " + status);
            Thread.sleep(500); // Demonstrates sleep()

            // Step 2: Calculating totals
            status = "Calculating totals...";
            System.out.println("[Bill Processing] " + status);
            Thread.sleep(500);

            // Step 3: Applying discounts
            status = "Applying discounts...";
            System.out.println("[Bill Processing] " + status);
            Thread.sleep(500);

            // Step 4: Generating bill
            status = "Generating bill...";
            System.out.println("[Bill Processing] " + status);
            Thread.sleep(500);

            // Step 5: Finalizing
            status = "Finalizing...";
            System.out.println("[Bill Processing] " + status);
            Thread.sleep(500);

            status = "Completed";
            System.out.println("[Bill Processing] Bill " + bill.getBillId() + " processed successfully!");

        } catch (InterruptedException e) {
            status = "Interrupted";
            System.err.println("[Bill Processing] Processing interrupted");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            status = "Failed";
            System.err.println("[Bill Processing] Error: " + e.getMessage());
        } finally {
            processing = false;
        }
    }

    /**
     * Starts the processing thread
     * Demonstrates MULTITHREADING - start()
     * 
     * @return Thread instance
     */
    public Thread startProcessing() {
        Thread thread = new Thread(this, "BillProcessingThread-" + bill.getBillId());
        thread.start();
        return thread;
    }

    /**
     * Checks if processing is in progress
     * 
     * @return true if processing
     */
    public boolean isProcessing() {
        return processing;
    }

    /**
     * Gets the current status
     * 
     * @return Current status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Gets the bill being processed
     * 
     * @return Bill
     */
    public Bill getBill() {
        return bill;
    }
}
