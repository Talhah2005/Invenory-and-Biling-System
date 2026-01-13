package com.inventory.model;

import java.util.Objects;

/**
 * Abstract base class for all products in the inventory system.
 * Demonstrates INHERITANCE - extended by GroceryProduct, ClothProduct, and
 * ElectronicsProduct.
 * This class provides common functionality for all product types.
 */
public abstract class Product {
    protected String productId;
    protected String name;
    protected double price;
    protected int stock;
    protected Category category;
    protected String description;
    protected String vendorId; // Link to vendor

    /**
     * Constructor for Product
     */
    public Product(String productId, String name, double price, int stock,
            Category category, String description, String vendorId) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.description = description;
        this.vendorId = vendorId;
    }

    /**
     * Default constructor for deserialization
     */
    public Product() {
    }

    /**
     * Abstract method to calculate the final price of the product.
     * Each subclass implements its own pricing logic.
     * Demonstrates POLYMORPHISM.
     */
    public abstract double calculatePrice(int quantity);

    /**
     * Abstract method to get the specific product type.
     * 
     * @return String representing the product type
     */
    public abstract String getProductType();

    /**
     * Checks if the product has sufficient stock
     * 
     * @param quantity Required quantity
     * @return true if stock is sufficient
     */
    public boolean hasStock(int quantity) {
        return this.stock >= quantity;
    }

    /**
     * Reduces stock by the specified quantity
     * Synchronized to ensure thread safety
     * 
     * @param quantity Amount to reduce
     */
    public synchronized void reduceStock(int quantity) {
        if (hasStock(quantity)) {
            this.stock -= quantity;
        }
    }

    /**
     * Increases stock by the specified quantity
     * Synchronized to ensure thread safety
     * 
     * @param quantity Amount to add
     */
    public synchronized void addStock(int quantity) {
        this.stock += quantity;
    }

    /**
     * Checks if the product is low on stock
     * 
     * @param threshold Low stock threshold
     * @return true if stock is below threshold
     */
    public boolean isLowStock(int threshold) {
        return this.stock < threshold;
    }

    /**
     * Checks if the product is out of stock
     * 
     * @return true if stock is zero
     */
    public boolean isOutOfStock() {
        return this.stock == 0;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVendorId() {
        return vendorId != null ? vendorId : "None";
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Product product = (Product) o;
        return Objects.equals(productId, product.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", category=" + category +
                '}';
    }
}
