package com.inventory;

import com.inventory.util.PriceCalculator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PriceCalculator
 * Demonstrates UNIT TESTING with JUnit 5
 */
public class PriceCalculatorTest {

    @Test
    public void testCalculateWithTax() {
        double basePrice = 100.0;
        double expected = 118.0; // 100 + 18% tax
        double actual = PriceCalculator.calculateWithTax(basePrice);
        assertEquals(expected, actual, 0.01, "Price with tax should be 118.0");
    }

    @Test
    public void testCalculateTax() {
        double basePrice = 100.0;
        double expected = 18.0; // 18% of 100
        double actual = PriceCalculator.calculateTax(basePrice);
        assertEquals(expected, actual, 0.01, "Tax should be 18.0");
    }

    @Test
    public void testApplyDiscount() {
        double price = 100.0;
        double discountPercentage = 10.0;
        double expected = 90.0; // 100 - 10%
        double actual = PriceCalculator.applyDiscount(price, discountPercentage);
        assertEquals(expected, actual, 0.01, "Discounted price should be 90.0");
    }

    @Test
    public void testApplyDiscountZeroPercent() {
        double price = 100.0;
        double discountPercentage = 0.0;
        double expected = 100.0;
        double actual = PriceCalculator.applyDiscount(price, discountPercentage);
        assertEquals(expected, actual, 0.01, "Price should remain unchanged with 0% discount");
    }

    @Test
    public void testApplyDiscountFullPercent() {
        double price = 100.0;
        double discountPercentage = 100.0;
        double expected = 0.0;
        double actual = PriceCalculator.applyDiscount(price, discountPercentage);
        assertEquals(expected, actual, 0.01, "Price should be 0 with 100% discount");
    }

    @Test
    public void testCalculateTotal() {
        double unitPrice = 50.0;
        int quantity = 3;
        double expected = 150.0;
        double actual = PriceCalculator.calculateTotal(unitPrice, quantity);
        assertEquals(expected, actual, 0.01, "Total should be 150.0");
    }

    @Test
    public void testCalculateFinalTotal() {
        double basePrice = 100.0;
        int quantity = 2;
        double discountPercentage = 10.0;
        // (100 * 2) = 200
        // 200 - 10% = 180
        // 180 + 18% tax = 212.4
        double expected = 212.4;
        double actual = PriceCalculator.calculateFinalTotal(basePrice, quantity, discountPercentage);
        assertEquals(expected, actual, 0.01, "Final total should be 212.4");
    }

    @Test
    public void testNegativePriceThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            PriceCalculator.calculateWithTax(-10.0);
        }, "Negative price should throw IllegalArgumentException");
    }

    @Test
    public void testInvalidDiscountPercentageThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            PriceCalculator.applyDiscount(100.0, 150.0);
        }, "Discount > 100% should throw IllegalArgumentException");
    }

    @Test
    public void testNegativeDiscountThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            PriceCalculator.applyDiscount(100.0, -10.0);
        }, "Negative discount should throw IllegalArgumentException");
    }

    @Test
    public void testFormatPrice() {
        double price = 123.456;
        String expected = "$123.46";
        String actual = PriceCalculator.formatPrice(price);
        assertEquals(expected, actual, "Formatted price should be $123.46");
    }

    @Test
    public void testRoundPrice() {
        double price = 123.456;
        double expected = 123.46;
        double actual = PriceCalculator.roundPrice(price);
        assertEquals(expected, actual, 0.001, "Rounded price should be 123.46");
    }
}
