package com.inventory.exception;

/**
 * Custom exception for invalid quantity inputs.
 * Demonstrates EXCEPTION HANDLING with custom checked exception.
 */
public class InvalidQuantityException extends Exception {
    private int invalidQuantity;

    /**
     * Constructor with message
     */
    public InvalidQuantityException(String message) {
        super(message);
    }

    /**
     * Constructor with quantity
     */
    public InvalidQuantityException(int invalidQuantity) {
        super(String.format("Invalid quantity: %d. Quantity must be greater than 0.", invalidQuantity));
        this.invalidQuantity = invalidQuantity;
    }

    /**
     * Constructor with message and cause
     */
    public InvalidQuantityException(String message, Throwable cause) {
        super(message, cause);
    }

    // Getter
    public int getInvalidQuantity() {
        return invalidQuantity;
    }
}
