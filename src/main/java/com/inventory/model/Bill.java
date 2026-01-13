package com.inventory.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Bill class represents a customer bill/invoice.
 * Demonstrates GENERICS with List<BillItem>.
 */
public class Bill {
    private String billId;
    private LocalDateTime billDate;
    private List<BillItem> items; // Demonstrates GENERICS
    private double subtotal;
    private double tax;
    private double discount;
    private double totalAmount;
    private String customerName;

    // Tax rate (18% GST)
    private static final double TAX_RATE = 0.18;

    /**
     * Constructor for Bill
     */
    public Bill() {
        this.billId = generateBillNumber();
        this.billDate = LocalDateTime.now();
        this.items = new ArrayList<>(); // GENERICS: List<BillItem>
        this.subtotal = 0.0;
        this.tax = 0.0;
        this.discount = 0.0;
        this.totalAmount = 0.0;
    }

    /**
     * Constructor with customer name
     */
    public Bill(String customerName) {
        this();
        this.customerName = customerName;
    }

    /**
     * Generates a unique bill number
     * Format: BILL-YYYYMMDD-XXXX
     */
    public String generateBillNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uniquePart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "BILL-" + datePart + "-" + uniquePart;
    }

    /**
     * Adds an item to the bill
     * Demonstrates GENERICS usage
     * 
     * @param item BillItem to add
     */
    public void addItem(BillItem item) {
        this.items.add(item);
        calculateTotal();
    }

    /**
     * Adds an item to the bill with product and quantity
     * 
     * @param product  Product to add
     * @param quantity Quantity to add
     */
    public void addItem(Product product, int quantity) {
        BillItem item = new BillItem(product, quantity);
        addItem(item);
    }

    /**
     * Removes an item from the bill
     * 
     * @param index Index of item to remove
     */
    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            calculateTotal();
        }
    }

    /**
     * Calculates the total amount including tax and discount
     */
    public void calculateTotal() {
        // Calculate subtotal from all items
        this.subtotal = items.stream()
                .mapToDouble(BillItem::getSubtotal)
                .sum();

        // Calculate tax
        this.tax = this.subtotal * TAX_RATE;

        // Calculate total (subtotal + tax - discount)
        this.totalAmount = this.subtotal + this.tax - this.discount;
    }

    /**
     * Applies a discount to the bill
     * 
     * @param discountAmount Discount amount
     */
    public void applyDiscount(double discountAmount) {
        this.discount = discountAmount;
        calculateTotal();
    }

    /**
     * Applies a percentage discount
     * 
     * @param percentage Discount percentage (0-100)
     */
    public void applyPercentageDiscount(double percentage) {
        if (percentage >= 0 && percentage <= 100) {
            this.discount = this.subtotal * (percentage / 100.0);
            calculateTotal();
        }
    }

    /**
     * Gets the number of items in the bill
     * 
     * @return Number of items
     */
    public int getItemCount() {
        return items.size();
    }

    /**
     * Checks if the bill is empty
     * 
     * @return true if no items
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Generates a formatted bill string for printing
     * 
     * @return Formatted bill
     */
    public String generatePrintableBill() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("           INVENTORY MANAGEMENT SYSTEM          \n");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("Bill No: ").append(billId).append("\n");
        sb.append("Date: ").append(billDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))).append("\n");
        if (customerName != null && !customerName.isEmpty()) {
            sb.append("Customer: ").append(customerName).append("\n");
        }
        sb.append("───────────────────────────────────────────────\n");
        sb.append(String.format("%-20s %8s %10s %12s\n", "Item", "Qty", "Price", "Subtotal"));
        sb.append("───────────────────────────────────────────────\n");

        for (BillItem item : items) {
            String itemName = item.getProduct().getName();
            if (itemName.length() > 20) {
                itemName = itemName.substring(0, 17) + "...";
            }
            sb.append(String.format("%-20s %8d %10.2f %12.2f\n",
                    itemName,
                    item.getQuantity(),
                    item.getProduct().getPrice(),
                    item.getSubtotal()));
        }

        sb.append("───────────────────────────────────────────────\n");
        sb.append(String.format("%-41s %12.2f\n", "Subtotal:", subtotal));
        sb.append(String.format("%-41s %12.2f\n", "Tax (18%):", tax));
        if (discount > 0) {
            sb.append(String.format("%-41s %12.2f\n", "Discount:", discount));
        }
        sb.append("═══════════════════════════════════════════════\n");
        sb.append(String.format("%-41s %12.2f\n", "TOTAL:", totalAmount));
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("        Thank you for your business!           \n");
        sb.append("═══════════════════════════════════════════════\n");

        return sb.toString();
    }

    // Getters and Setters
    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }

    public LocalDateTime getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDateTime billDate) {
        this.billDate = billDate;
    }

    public List<BillItem> getItems() {
        return items;
    }

    public void setItems(List<BillItem> items) {
        this.items = items;
        calculateTotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTax() {
        return tax;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "billId='" + billId + '\'' +
                ", billDate=" + billDate +
                ", itemCount=" + items.size() +
                ", totalAmount=" + String.format("%.2f", totalAmount) +
                '}';
    }
}
