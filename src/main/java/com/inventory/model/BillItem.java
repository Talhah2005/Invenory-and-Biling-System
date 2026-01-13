package com.inventory.model;

/**
 * BillItem class represents a single item in a bill.
 * Contains product information and quantity.
 */
public class BillItem {
    private Product product;
    private int quantity;
    private double subtotal;

    /**
     * Constructor for BillItem
     */
    public BillItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.subtotal = calculateSubtotal();
    }

    /**
     * Default constructor for deserialization
     */
    public BillItem() {
    }

    /**
     * Calculates the subtotal for this item
     * Uses the product's calculatePrice method which includes discounts
     * @return Subtotal amount
     */
    public double calculateSubtotal() {
        if (product != null) {
            this.subtotal = product.calculatePrice(quantity);
            return this.subtotal;
        }
        return 0.0;
    }

    // Getters and Setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        calculateSubtotal();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "BillItem{" +
                "product=" + (product != null ? product.getName() : "null") +
                ", quantity=" + quantity +
                ", subtotal=" + String.format("%.2f", subtotal) +
                '}';
    }
}
