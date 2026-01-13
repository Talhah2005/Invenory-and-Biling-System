package com.inventory.database;

import com.inventory.model.Product;
import com.inventory.exception.DatabaseException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.model.Category;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * In-Memory Product Repository (No MongoDB Required!)
 * Stores products in memory for testing without database
 */
public class InMemoryProductRepository {

    private final Map<String, Product> products;

    public InMemoryProductRepository() {
        this.products = new HashMap<>();
    }

    /**
     * Save a product
     */
    public void save(Product product) throws DatabaseException {
        if (product == null || product.getProductId() == null) {
            throw new DatabaseException("Invalid product");
        }
        products.put(product.getProductId(), product);
    }

    /**
     * Find product by ID
     */
    public Product findById(String productId) throws ProductNotFoundException {
        Product product = products.get(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        return product;
    }

    /**
     * Find all products
     */
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    /**
     * Find products by category
     */
    public List<Product> findByCategory(Category category) {
        return products.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
    }

    /**
     * Update product
     */
    public void update(Product product) throws DatabaseException, ProductNotFoundException {
        if (!products.containsKey(product.getProductId())) {
            throw new ProductNotFoundException(product.getProductId());
        }
        products.put(product.getProductId(), product);
    }

    /**
     * Delete product
     */
    public void delete(String productId) throws ProductNotFoundException {
        if (!products.containsKey(productId)) {
            throw new ProductNotFoundException(productId);
        }
        products.remove(productId);
    }

    /**
     * Check if product exists
     */
    public boolean exists(String productId) {
        return products.containsKey(productId);
    }

    /**
     * Get products with low stock
     */
    public List<Product> findLowStock(int threshold) {
        return products.values().stream()
                .filter(p -> p.getStock() <= threshold && p.getStock() > 0)
                .collect(Collectors.toList());
    }

    /**
     * Get out of stock products
     */
    public List<Product> findOutOfStock() {
        return products.values().stream()
                .filter(Product::isOutOfStock)
                .collect(Collectors.toList());
    }

    /**
     * Count all products
     */
    public long count() {
        return products.size();
    }

    /**
     * Clear all products
     */
    public void clear() {
        products.clear();
    }
}
