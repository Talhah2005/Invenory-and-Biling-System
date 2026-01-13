package com.inventory.exception;

/**
 * Custom exception for database operation failures.
 * Demonstrates EXCEPTION HANDLING with custom checked exception.
 */
public class DatabaseException extends Exception {
    private String operation;

    /**
     * Constructor with message
     */
    public DatabaseException(String message) {
        super(message);
    }

    /**
     * Constructor with operation and message
     */
    public DatabaseException(String operation, String message) {
        super(String.format("Database operation '%s' failed: %s", operation, message));
        this.operation = operation;
    }

    /**
     * Constructor with message and cause
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructor with operation, message, and cause
     */
    public DatabaseException(String operation, String message, Throwable cause) {
        super(String.format("Database operation '%s' failed: %s", operation, message), cause);
        this.operation = operation;
    }

    // Getter
    public String getOperation() {
        return operation;
    }
}
