package com.inventory.model;

/**
 * Enum representing product categories in the inventory system.
 * Used for categorizing products into different types.
 */
public enum Category {
    GROCERY("Grocery"),
    CLOTHING("Clothing"),
    ELECTRONICS("Electronics");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
