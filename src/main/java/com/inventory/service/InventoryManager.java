package com.inventory.service;

import com.inventory.database.ProductRepository;
import com.inventory.exception.DatabaseException;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.InvalidQuantityException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.model.Category;
import com.inventory.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Inventory Manager service with thread-safe operations.
 * Demonstrates SYNCHRONIZATION using synchronized methods and ReentrantLock.
 * Demonstrates GENERICS with List<Product>.
 */
public class InventoryManager {
    private final ProductRepository productRepository;
    private final ReentrantLock stockLock; // Demonstrates LOCKS for synchronization
    private List<Product> cachedProducts; // GENERICS: List<Product>

    /**
     * Constructor
     */
    public InventoryManager() {
        this.productRepository = new ProductRepository();
        this.stockLock = new ReentrantLock();
        this.cachedProducts = new ArrayList<>();
        loadProductsFromDatabase();
    }

    /**
     * Loads products from database into cache
     */
    private void loadProductsFromDatabase() {
        try {
            cachedProducts = productRepository.findAll();
            System.out.println("Loaded " + cachedProducts.size() + " products from database");
        } catch (DatabaseException e) {
            System.err.println("Failed to load products: " + e.getMessage());
            cachedProducts = new ArrayList<>();
        }
    }

    /**
     * Adds a new product to inventory
     * Demonstrates EXCEPTION HANDLING
     * 
     * @param product Product to add
     * @throws DatabaseException if database operation fails
     */
    public synchronized void addProduct(Product product) throws DatabaseException {
        productRepository.save(product);
        cachedProducts.add(product);
        System.out.println("Product added to inventory: " + product.getName());
    }

    /**
     * Updates an existing product
     * 
     * @param product Product to update
     * @throws DatabaseException        if update fails
     * @throws ProductNotFoundException if product not found
     */
    public synchronized void updateProduct(Product product) throws DatabaseException, ProductNotFoundException {
        Product existing = getProductById(product.getProductId());
        if (existing == null) {
            throw new ProductNotFoundException(product.getProductId(), true);
        }

        productRepository.update(product);

        // Update cache
        for (int i = 0; i < cachedProducts.size(); i++) {
            if (cachedProducts.get(i).getProductId().equals(product.getProductId())) {
                cachedProducts.set(i, product);
                break;
            }
        }

        System.out.println("Product updated: " + product.getName());
    }

    /**
     * Updates stock for a product - Thread-safe with ReentrantLock
     * Demonstrates SYNCHRONIZATION with locks
     * 
     * @param productId Product ID
     * @param quantity  Quantity to add (positive) or remove (negative)
     * @throws InsufficientStockException if removing more than available
     * @throws ProductNotFoundException   if product not found
     * @throws DatabaseException          if database operation fails
     */
    public void updateStock(String productId, int quantity)
            throws InsufficientStockException, ProductNotFoundException, DatabaseException {

        stockLock.lock(); // Acquire lock for thread safety
        try {
            Product product = getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException(productId, true);
            }

            int newStock = product.getStock() + quantity;

            if (newStock < 0) {
                throw new InsufficientStockException(productId, Math.abs(quantity), product.getStock());
            }

            product.setStock(newStock);
            productRepository.updateStock(productId, newStock);

            System.out.println("Stock updated for " + product.getName() + ": " + newStock);
        } finally {
            stockLock.unlock(); // Always release lock
        }
    }

    /**
     * Reduces stock when a product is sold
     * Demonstrates EXCEPTION HANDLING
     * 
     * @param productId Product ID
     * @param quantity  Quantity to reduce
     * @throws InsufficientStockException if not enough stock
     * @throws InvalidQuantityException   if quantity is invalid
     * @throws ProductNotFoundException   if product not found
     * @throws DatabaseException          if database operation fails
     */
    public void reduceStock(String productId, int quantity)
            throws InsufficientStockException, InvalidQuantityException, ProductNotFoundException, DatabaseException {

        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }

        stockLock.lock();
        try {
            Product product = getProductById(productId);
            if (product == null) {
                throw new ProductNotFoundException(productId, true);
            }

            if (!product.hasStock(quantity)) {
                throw new InsufficientStockException(productId, quantity, product.getStock());
            }

            product.reduceStock(quantity);
            productRepository.updateStock(productId, product.getStock());

            System.out.println("Stock reduced for " + product.getName() + ": -" + quantity);
        } finally {
            stockLock.unlock();
        }
    }

    /**
     * Gets a product by ID
     * 
     * @param productId Product ID
     * @return Product or null if not found
     */
    public Product getProductById(String productId) {
        for (Product product : cachedProducts) {
            if (product.getProductId().equals(productId)) {
                return product;
            }
        }
        return null;
    }

    /**
     * Gets all products
     * Demonstrates GENERICS
     * 
     * @return List of all products
     */
    public List<Product> getAllProducts() {
        return new ArrayList<>(cachedProducts); // Return copy for thread safety
    }

    /**
     * Gets products by category
     * 
     * @param category Product category
     * @return List of products in category
     */
    public List<Product> getProductsByCategory(Category category) {
        List<Product> result = new ArrayList<>();
        for (Product product : cachedProducts) {
            if (product.getCategory() == category) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Gets products with low stock
     * 
     * @param threshold Stock threshold
     * @return List of low stock products
     */
    public List<Product> getLowStockProducts(int threshold) {
        List<Product> lowStockProducts = new ArrayList<>();
        for (Product product : cachedProducts) {
            if (product.isLowStock(threshold)) {
                lowStockProducts.add(product);
            }
        }
        return lowStockProducts;
    }

    /**
     * Gets out of stock products
     * 
     * @return List of out of stock products
     */
    public List<Product> getOutOfStockProducts() {
        List<Product> outOfStock = new ArrayList<>();
        for (Product product : cachedProducts) {
            if (product.isOutOfStock()) {
                outOfStock.add(product);
            }
        }
        return outOfStock;
    }

    /**
     * Deletes a product
     * 
     * @param productId Product ID
     * @throws DatabaseException        if delete fails
     * @throws ProductNotFoundException if product not found
     */
    public synchronized void deleteProduct(String productId)
            throws DatabaseException, ProductNotFoundException {

        Product product = getProductById(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId, true);
        }

        productRepository.delete(productId);
        cachedProducts.remove(product);

        System.out.println("Product deleted: " + productId);
    }

    /**
     * Refreshes the product cache from database
     */
    public synchronized void refreshCache() {
        loadProductsFromDatabase();
    }

    /**
     * Generates the next Product ID based on category
     * e.g., GR016, CL010, EL005
     * 
     * @param category The product category
     * @return A unique sequential Product ID
     */
    public String generateNextProductId(Category category) {
        String prefix;
        switch (category) {
            case GROCERY:
                prefix = "GR";
                break;
            case CLOTHING:
                prefix = "CL";
                break;
            case ELECTRONICS:
                prefix = "EL";
                break;
            default:
                prefix = "PRD";
                break;
        }

        int maxNum = 0;
        for (Product p : cachedProducts) {
            if (p.getProductId().startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(p.getProductId().substring(prefix.length()));
                    if (num > maxNum)
                        maxNum = num;
                } catch (NumberFormatException e) {
                    // Ignore non-standard IDs
                }
            }
        }

        return String.format("%s%03d", prefix, maxNum + 1);
    }

    /**
     * Gets the total number of products
     * 
     * @return Product count
     */
    public int getProductCount() {
        return cachedProducts.size();
    }

    /**
     * Gets the total inventory value
     * 
     * @return Total value of all products
     */
    public double getTotalInventoryValue() {
        double total = 0.0;
        for (Product product : cachedProducts) {
            total += product.getPrice() * product.getStock();
        }
        return total;
    }
}
