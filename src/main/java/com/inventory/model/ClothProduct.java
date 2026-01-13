package com.inventory.model;

import java.time.LocalDate;
import java.time.Month;

/**
 * ClothProduct class - extends Product
 * Demonstrates INHERITANCE by extending the base Product class.
 * Represents clothing items with size, color, and seasonal discounts.
 */
public class ClothProduct extends Product {
    private String size;
    private String color;
    private String material;
    private String brand;

    /**
     * Constructor for ClothProduct
     */
    public ClothProduct(String productId, String name, double price, int stock,
            String description, String vendorId, String size,
            String color, String material, String brand) {
        super(productId, name, price, stock, Category.CLOTHING, description, vendorId);
        this.size = size;
        this.color = color;
        this.material = material;
        this.brand = brand;
    }

    /**
     * Default constructor for deserialization
     */
    public ClothProduct() {
        super();
        this.category = Category.CLOTHING;
    }

    /**
     * Calculates price with seasonal discounts
     * Demonstrates POLYMORPHISM - overriding abstract method
     */
    @Override
    public double calculatePrice(int quantity) {
        double basePrice = this.price * quantity;
        double discount = calculateSeasonalDiscount();
        return basePrice * (1 - discount);
    }

    /**
     * Calculates seasonal discount based on current month
     * 
     * @return discount percentage (0.0 to 0.4)
     */
    private double calculateSeasonalDiscount() {
        LocalDate now = LocalDate.now();
        Month currentMonth = now.getMonth();

        // End of season sales
        switch (currentMonth) {
            case JANUARY:
            case FEBRUARY:
                return 0.4; // 40% off winter clearance
            case JUNE:
            case JULY:
                return 0.3; // 30% off summer sale
            case NOVEMBER:
            case DECEMBER:
                return 0.2; // 20% off holiday season
            default:
                return 0.0; // No seasonal discount
        }
    }

    /**
     * Gets the current season
     * 
     * @return Season name
     */
    public String getCurrentSeason() {
        Month currentMonth = LocalDate.now().getMonth();

        if (currentMonth == Month.DECEMBER || currentMonth == Month.JANUARY || currentMonth == Month.FEBRUARY) {
            return "Winter";
        } else if (currentMonth == Month.MARCH || currentMonth == Month.APRIL || currentMonth == Month.MAY) {
            return "Spring";
        } else if (currentMonth == Month.JUNE || currentMonth == Month.JULY || currentMonth == Month.AUGUST) {
            return "Summer";
        } else {
            return "Fall";
        }
    }

    @Override
    public String getProductType() {
        return "Clothing";
    }

    // Getters and Setters
    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    @Override
    public String toString() {
        return "ClothProduct{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", size='" + size + '\'' +
                ", color='" + color + '\'' +
                ", material='" + material + '\'' +
                ", brand='" + brand + '\'' +
                '}';
    }
}
