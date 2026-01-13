package com.inventory.service;

import com.inventory.database.BillRepository;
import com.inventory.exception.DatabaseException;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.InvalidQuantityException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.model.Bill;
import com.inventory.model.BillItem;
import com.inventory.model.Product;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Billing Service with thread-safe bill processing.
 * Demonstrates SYNCHRONIZATION for concurrent bill processing.
 */
public class BillingService {
    private final BillRepository billRepository;
    private final InventoryManager inventoryManager;
    private final ReentrantLock billingLock; // For thread-safe billing

    /**
     * Constructor
     */
    public BillingService(InventoryManager inventoryManager) {
        this.billRepository = new BillRepository();
        this.inventoryManager = inventoryManager;
        this.billingLock = new ReentrantLock();
    }

    /**
     * Creates a new bill
     * 
     * @return New Bill object
     */
    public Bill createBill() {
        return new Bill();
    }

    /**
     * Creates a new bill with customer name
     * 
     * @param customerName Customer name
     * @return New Bill object
     */
    public Bill createBill(String customerName) {
        return new Bill(customerName);
    }

    /**
     * Adds an item to a bill
     * Demonstrates EXCEPTION HANDLING
     * 
     * @param bill      Bill to add item to
     * @param productId Product ID
     * @param quantity  Quantity
     * @throws ProductNotFoundException   if product not found
     * @throws InvalidQuantityException   if quantity is invalid
     * @throws InsufficientStockException if not enough stock
     */
    public void addItemToBill(Bill bill, String productId, int quantity)
            throws ProductNotFoundException, InvalidQuantityException, InsufficientStockException {

        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }

        Product product = inventoryManager.getProductById(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId, true);
        }

        if (!product.hasStock(quantity)) {
            throw new InsufficientStockException(productId, quantity, product.getStock());
        }

        bill.addItem(product, quantity);
        System.out.println("Added to bill: " + product.getName() + " x" + quantity);
    }

    /**
     * Processes and finalizes a bill
     * Demonstrates SYNCHRONIZATION with ReentrantLock
     * Reduces stock for all items in the bill
     * 
     * @param bill Bill to process
     * @throws DatabaseException          if database operation fails
     * @throws InsufficientStockException if stock becomes insufficient
     * @throws InvalidQuantityException   if quantity is invalid
     * @throws ProductNotFoundException   if product not found
     */
    public void processBill(Bill bill)
            throws DatabaseException, InsufficientStockException, InvalidQuantityException, ProductNotFoundException {

        billingLock.lock(); // Acquire lock for thread-safe processing
        try {
            if (bill.isEmpty()) {
                throw new IllegalStateException("Cannot process an empty bill");
            }

            // Reduce stock for all items
            for (BillItem item : bill.getItems()) {
                inventoryManager.reduceStock(
                        item.getProduct().getProductId(),
                        item.getQuantity());
            }

            // Save bill to database
            billRepository.saveBill(bill);

            System.out.println("Bill processed successfully: " + bill.getBillId());
            System.out.println("Total Amount: $" + String.format("%.2f", bill.getTotalAmount()));

        } finally {
            billingLock.unlock(); // Always release lock
        }
    }

    /**
     * Prints a bill
     * 
     * @param bill Bill to print
     * @return Formatted bill string
     */
    public String printBill(Bill bill) {
        return bill.generatePrintableBill();
    }

    /**
     * Gets a bill by ID
     * 
     * @param billId Bill ID
     * @return Bill or null if not found
     * @throws DatabaseException if query fails
     */
    public Bill getBillById(String billId) throws DatabaseException {
        return billRepository.findBillById(billId);
    }

    /**
     * Applies a discount to a bill
     * 
     * @param bill               Bill to apply discount to
     * @param discountPercentage Discount percentage (0-100)
     */
    public void applyDiscount(Bill bill, double discountPercentage) {
        if (discountPercentage >= 0 && discountPercentage <= 100) {
            bill.applyPercentageDiscount(discountPercentage);
            System.out.println("Discount applied: " + discountPercentage + "%");
        }
    }

    /**
     * Removes an item from a bill
     * 
     * @param bill  Bill to remove item from
     * @param index Index of item to remove
     */
    public void removeItemFromBill(Bill bill, int index) {
        if (index >= 0 && index < bill.getItemCount()) {
            bill.removeItem(index);
            System.out.println("Item removed from bill");
        }
    }
}
