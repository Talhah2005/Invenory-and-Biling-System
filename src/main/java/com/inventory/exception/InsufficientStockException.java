package com.inventory.exception;

/**
 * Custom exception for insufficient stock scenarios.
 * Demonstrates EXCEPTION HANDLING with custom checked exception.
 */
public class InsufficientStockException extends Exception {
    private String productId;
    private int requestedQuantity;
    private int availableStock;

    /**
     * Constructor with message
     */
    public InsufficientStockException(String message) {
        super(message);
    }

    /**
     * Constructor with detailed information
     */
    public InsufficientStockException(String productId, int requestedQuantity, int availableStock) {
        super(String.format("Insufficient stock for product %s. Requested: %d, Available: %d",
                productId, requestedQuantity, availableStock));
        this.productId = productId;
        this.requestedQuantity = requestedQuantity;
        this.availableStock = availableStock;
    }

    /**
     * Constructor with message and cause
     */
    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }

    // Getters
    public String getProductId() {
        return productId;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public int getAvailableStock() {
        return availableStock;
    }
}
