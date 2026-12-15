package com.inventory;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.Supplier;
import com.inventory.entity.TransactionType;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.InvalidOperationException;
import com.inventory.service.StockInProcessor;
import com.inventory.service.StockOutProcessor;
import com.inventory.service.StockTransactionProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests verifying domain encapsulation, inventory valuation,
 * polymorphic Stock IN / Stock OUT processing, and exception handling.
 */
class StockProcessorAndDomainTest {

    private Product sampleProduct;
    private StockTransactionProcessor stockInProcessor;
    private StockTransactionProcessor stockOutProcessor;

    @BeforeEach
    void setUp() {
        Supplier supplier = new Supplier("TechSource", "+91 98450 11223", "sales@techsource.in", "Bengaluru");
        sampleProduct = new Product(
                "PRD-2001",
                "Mechanical Keyboard",
                "Accessories",
                "RGB Mechanical Keyboard",
                new BigDecimal("2500.00"),
                new BigDecimal("3499.00"),
                10,
                5,
                supplier
        );
        stockInProcessor = new StockInProcessor();
        stockOutProcessor = new StockOutProcessor();
    }

    @Test
    void stockInProcessorIncreasesQuantityAndRecordsAuditSnapshot() {
        StockTransaction tx = stockInProcessor.process(sampleProduct, 5, "Restock batch", "admin");

        assertEquals(TransactionType.IN, tx.getTransactionType());
        assertEquals(10, tx.getPreviousQuantity());
        assertEquals(15, tx.getResultingQuantity());
        assertEquals(15, sampleProduct.getAvailableQuantity());
        assertFalse(sampleProduct.isLowStock());
    }

    @Test
    void stockOutProcessorDecreasesQuantityAndTriggersLowStockFlag() {
        StockTransaction tx = stockOutProcessor.process(sampleProduct, 6, "Office dispatch", "admin");

        assertEquals(TransactionType.OUT, tx.getTransactionType());
        assertEquals(10, tx.getPreviousQuantity());
        assertEquals(4, tx.getResultingQuantity());
        assertEquals(4, sampleProduct.getAvailableQuantity());
        assertTrue(sampleProduct.isLowStock());
    }

    @Test
    void stockOutProcessorPreventsInsufficientStock() {
        assertThrows(InsufficientStockException.class,
                () -> stockOutProcessor.process(sampleProduct, 12, "Too many units", "admin"));
        assertEquals(10, sampleProduct.getAvailableQuantity());
    }

    @Test
    void negativeOrZeroQuantityThrowsInvalidOperationException() {
        assertThrows(InvalidOperationException.class,
                () -> stockInProcessor.process(sampleProduct, 0, "Invalid", "admin"));
        assertThrows(InvalidOperationException.class,
                () -> stockOutProcessor.process(sampleProduct, -3, "Invalid", "admin"));
    }

    @Test
    void calculateInventoryValueUsesPurchasePriceTimesAvailableQuantity() {
        assertEquals(0, new BigDecimal("25000.00").compareTo(sampleProduct.calculateInventoryValue()));
    }
}
