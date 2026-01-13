package com.inventory.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * GroceryProduct class - extends Product
 * Demonstrates INHERITANCE by extending the base Product class.
 * Represents grocery items with expiry dates and weight.
 */
public class GroceryProduct extends Product {
    private LocalDate expiryDate;
    private double weight; // in kg
    private String manufacturer;

    /**
     * Constructor for GroceryProduct
     */
    public GroceryProduct(String productId, String name, double price, int stock,
            String description, String vendorId, LocalDate expiryDate,
            double weight, String manufacturer) {
        super(productId, name, price, stock, Category.GROCERY, description, vendorId);
        this.expiryDate = expiryDate;
        this.weight = weight;
        this.manufacturer = manufacturer;
    }

    /**
     * Default constructor for deserialization
     */
    public GroceryProduct() {
        super();
        this.category = Category.GROCERY;
    }

    /**
     * Calculates price with expiry-based discounts
     * Products near expiry get automatic discounts
     * Demonstrates POLYMORPHISM - overriding abstract method
     */
    @Override
    public double calculatePrice(int quantity) {
        double basePrice = this.price * quantity;
        double discount = calculateExpiryDiscount();
        return basePrice * (1 - discount);
    }

    /**
     * Calculates discount based on days until expiry
     * 
     * @return discount percentage (0.0 to 0.5)
     */
    private double calculateExpiryDiscount() {
        if (expiryDate == null) {
            return 0.0;
        }

        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);

        if (daysUntilExpiry < 0) {
            return 0.5; // 50% off for expired items (clearance)
        } else if (daysUntilExpiry <= 3) {
            return 0.3; // 30% off for items expiring in 3 days
        } else if (daysUntilExpiry <= 7) {
            return 0.15; // 15% off for items expiring in a week
        }
        return 0.0; // No discount
    }

    /**
     * Checks if the product is expired
     * 
     * @return true if expired
     */
    public boolean isExpired() {
        return expiryDate != null && LocalDate.now().isAfter(expiryDate);
    }

    /**
     * Checks if the product is near expiry
     * 
     * @param days Number of days threshold
     * @return true if expiring within specified days
     */
    public boolean isNearExpiry(int days) {
        if (expiryDate == null)
            return false;
        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        return daysUntilExpiry >= 0 && daysUntilExpiry <= days;
    }

    @Override
    public String getProductType() {
        return "Grocery";
    }

    // Getters and Setters
    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    @Override
    public String toString() {
        return "GroceryProduct{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", expiryDate=" + expiryDate +
                ", weight=" + weight + "kg" +
                ", manufacturer='" + manufacturer + '\'' +
                '}';
    }
}
