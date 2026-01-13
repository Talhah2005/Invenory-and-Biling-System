package com.inventory.util;

/**
 * Price Calculator utility class.
 * Contains static methods for price calculations.
 * Used in unit testing to demonstrate testing practices.
 */
public class PriceCalculator {

    // Tax rate (18% GST)
    private static final double TAX_RATE = 0.18;

    /**
     * Private constructor to prevent instantiation
     */
    private PriceCalculator() {
    }

    /**
     * Calculates price with tax
     * 
     * @param basePrice Base price
     * @return Price with tax
     */
    public static double calculateWithTax(double basePrice) {
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative");
        }
        return basePrice * (1 + TAX_RATE);
    }

    /**
     * Calculates tax amount
     * 
     * @param basePrice Base price
     * @return Tax amount
     */
    public static double calculateTax(double basePrice) {
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative");
        }
        return basePrice * TAX_RATE;
    }

    /**
     * Applies discount to a price
     * 
     * @param price              Original price
     * @param discountPercentage Discount percentage (0-100)
     * @return Discounted price
     */
    public static double applyDiscount(double price, double discountPercentage) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        return price * (1 - discountPercentage / 100.0);
    }

    /**
     * Calculates total for multiple items
     * 
     * @param unitPrice Unit price
     * @param quantity  Quantity
     * @return Total price
     */
    public static double calculateTotal(double unitPrice, int quantity) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        return unitPrice * quantity;
    }

    /**
     * Calculates total with tax and discount
     * 
     * @param basePrice          Base price
     * @param quantity           Quantity
     * @param discountPercentage Discount percentage (0-100)
     * @return Final total
     */
    public static double calculateFinalTotal(double basePrice, int quantity, double discountPercentage) {
        double subtotal = calculateTotal(basePrice, quantity);
        double discounted = applyDiscount(subtotal, discountPercentage);
        return calculateWithTax(discounted);
    }

    /**
     * Formats price as currency string
     * 
     * @param price Price to format
     * @return Formatted price string
     */
    public static String formatPrice(double price) {
        return String.format("$%.2f", price);
    }

    /**
     * Rounds price to 2 decimal places
     * 
     * @param price Price to round
     * @return Rounded price
     */
    public static double roundPrice(double price) {
        return Math.round(price * 100.0) / 100.0;
    }
}
