package com.inventory.exception;

/**
 * Custom exception for product not found scenarios.
 * Demonstrates EXCEPTION HANDLING with custom checked exception.
 */
public class ProductNotFoundException extends Exception {
    private String productId;

    /**
     * Constructor with message
     */
    public ProductNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with product ID
     */
    public ProductNotFoundException(String productId, boolean useId) {
        super(String.format("Product not found with ID: %s", productId));
        this.productId = productId;
    }

    /**
     * Constructor with message and cause
     */
    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Getter
    public String getProductId() {
        return productId;
    }
}
