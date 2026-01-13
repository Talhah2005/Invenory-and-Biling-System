package com.inventory.model;

/**
 * ElectronicsProduct class - extends Product
 * Demonstrates INHERITANCE by extending the base Product class.
 * Represents electronic items with warranty and brand information.
 */
public class ElectronicsProduct extends Product {
    private int warrantyPeriod; // in months
    private String brand;
    private String model;
    private double powerRating; // in watts

    /**
     * Constructor for ElectronicsProduct
     */
    public ElectronicsProduct(String productId, String name, double price, int stock,
            String description, String vendorId, int warrantyPeriod,
            String brand, String model, double powerRating) {
        super(productId, name, price, stock, Category.ELECTRONICS, description, vendorId);
        this.warrantyPeriod = warrantyPeriod;
        this.brand = brand;
        this.model = model;
        this.powerRating = powerRating;
    }

    /**
     * Default constructor for deserialization
     */
    public ElectronicsProduct() {
        super();
        this.category = Category.ELECTRONICS;
    }

    /**
     * Calculates price with warranty-based pricing
     * Longer warranty periods add to the price
     * Demonstrates POLYMORPHISM - overriding abstract method
     */
    @Override
    public double calculatePrice(int quantity) {
        double basePrice = this.price * quantity;
        double warrantyPremium = calculateWarrantyPremium();
        return basePrice * (1 + warrantyPremium);
    }

    /**
     * Calculates warranty premium based on warranty period
     * 
     * @return premium percentage (0.0 to 0.15)
     */
    private double calculateWarrantyPremium() {
        if (warrantyPeriod >= 36) {
            return 0.15; // 15% premium for 3+ year warranty
        } else if (warrantyPeriod >= 24) {
            return 0.10; // 10% premium for 2+ year warranty
        } else if (warrantyPeriod >= 12) {
            return 0.05; // 5% premium for 1+ year warranty
        }
        return 0.0; // No premium for less than 1 year
    }

    /**
     * Checks if the product has warranty
     * 
     * @return true if warranty period is greater than 0
     */
    public boolean hasWarranty() {
        return warrantyPeriod > 0;
    }

    /**
     * Gets warranty information as a formatted string
     * 
     * @return Warranty information
     */
    public String getWarrantyInfo() {
        if (!hasWarranty()) {
            return "No Warranty";
        }

        int years = warrantyPeriod / 12;
        int months = warrantyPeriod % 12;

        if (years > 0 && months > 0) {
            return years + " year(s) " + months + " month(s)";
        } else if (years > 0) {
            return years + " year(s)";
        } else {
            return months + " month(s)";
        }
    }

    @Override
    public String getProductType() {
        return "Electronics";
    }

    // Getters and Setters
    public int getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(int warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getPowerRating() {
        return powerRating;
    }

    public void setPowerRating(double powerRating) {
        this.powerRating = powerRating;
    }

    @Override
    public String toString() {
        return "ElectronicsProduct{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", warrantyPeriod=" + warrantyPeriod + " months" +
                ", powerRating=" + powerRating + "W" +
                '}';
    }
}
