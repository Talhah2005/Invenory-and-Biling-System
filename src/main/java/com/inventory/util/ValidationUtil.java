package com.inventory.util;

import com.inventory.exception.InvalidQuantityException;

/**
 * Validation utility class.
 * Contains static methods for input validation.
 */
public class ValidationUtil {

    /**
     * Private constructor to prevent instantiation
     */
    private ValidationUtil() {
    }

    /**
     * Validates quantity
     * 
     * @param quantity Quantity to validate
     * @throws InvalidQuantityException if quantity is invalid
     */
    public static void validateQuantity(int quantity) throws InvalidQuantityException {
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }
    }

    /**
     * Validates price
     * 
     * @param price Price to validate
     * @return true if valid
     */
    public static boolean validatePrice(double price) {
        return price >= 0;
    }

    /**
     * Validates product ID
     * 
     * @param productId Product ID to validate
     * @return true if valid
     */
    public static boolean validateProductId(String productId) {
        return productId != null && !productId.trim().isEmpty();
    }

    /**
     * Validates product name
     * 
     * @param name Product name to validate
     * @return true if valid
     */
    public static boolean validateProductName(String name) {
        return name != null && !name.trim().isEmpty() && name.length() >= 2;
    }

    /**
     * Validates stock quantity
     * 
     * @param stock Stock quantity to validate
     * @return true if valid
     */
    public static boolean validateStock(int stock) {
        return stock >= 0;
    }

    /**
     * Validates discount percentage
     * 
     * @param discountPercentage Discount percentage to validate
     * @return true if valid
     */
    public static boolean validateDiscountPercentage(double discountPercentage) {
        return discountPercentage >= 0 && discountPercentage <= 100;
    }

    /**
     * Validates string is not empty
     * 
     * @param value String to validate
     * @return true if not empty
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates numeric string
     * 
     * @param value String to validate
     * @return true if numeric
     */
    public static boolean isNumeric(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validates integer string
     * 
     * @param value String to validate
     * @return true if integer
     */
    public static boolean isInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
