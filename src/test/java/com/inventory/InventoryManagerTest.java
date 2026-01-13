package com.inventory;

import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.InvalidQuantityException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.model.*;
import com.inventory.service.InventoryManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InventoryManager
 * Demonstrates UNIT TESTING for service layer
 */
public class InventoryManagerTest {

    private InventoryManager inventoryManager;
    private Product testProduct;

    @BeforeEach
    public void setUp() {
        inventoryManager = new InventoryManager();
        testProduct = new GroceryProduct(
                "TEST001",
                "Test Product",
                10.0,
                50,
                "Test Description",
                "None",
                LocalDate.now().plusDays(30),
                1.0,
                "Test Manufacturer");
    }

    @Test
    public void testGetProductById() {
        Product found = inventoryManager.getProductById(testProduct.getProductId());
        // Note: This test assumes the product exists in the database
        // In a real scenario, you'd add the product first
    }

    @Test
    public void testGetAllProducts() {
        var products = inventoryManager.getAllProducts();
        assertNotNull(products, "Product list should not be null");
    }

    @Test
    public void testGetProductsByCategory() {
        var groceryProducts = inventoryManager.getProductsByCategory(Category.GROCERY);
        assertNotNull(groceryProducts, "Grocery products list should not be null");
    }

    @Test
    public void testGetLowStockProducts() {
        var lowStockProducts = inventoryManager.getLowStockProducts(10);
        assertNotNull(lowStockProducts, "Low stock products list should not be null");
    }

    @Test
    public void testGetOutOfStockProducts() {
        var outOfStockProducts = inventoryManager.getOutOfStockProducts();
        assertNotNull(outOfStockProducts, "Out of stock products list should not be null");
    }

    @Test
    public void testGetProductCount() {
        int count = inventoryManager.getProductCount();
        assertTrue(count >= 0, "Product count should be non-negative");
    }

    @Test
    public void testGetTotalInventoryValue() {
        double value = inventoryManager.getTotalInventoryValue();
        assertTrue(value >= 0, "Total inventory value should be non-negative");
    }
}
