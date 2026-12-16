package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.exception.InvalidOperationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Abstract template processor demonstrating INHERITANCE and the Template Method pattern.
 *
 * <p>Common validation, quantity snapshot capture, and {@link StockTransaction}
 * construction live here, while subclasses ({@link StockInProcessor} and
 * {@link StockOutProcessor}) override {@link #applyStockChange(Product, int)}
 * to provide polymorphic stock-mutation behavior.</p>
 */
public abstract class BaseStockProcessor implements StockTransactionProcessor {

    @Override
    public final StockTransaction process(Product product, int quantity, String remarks, String performedBy) {
        if (product == null) {
            throw new InvalidOperationException("Product must not be null for a stock transaction.");
        }
        if (quantity <= 0) {
            throw new InvalidOperationException("Transaction quantity must be greater than zero.");
        }

        int previousQuantity = product.getAvailableQuantity() != null ? product.getAvailableQuantity() : 0;

        // Polymorphic step: subclass applies Stock IN or Stock OUT rules
        applyStockChange(product, quantity);

        int resultingQuantity = product.getAvailableQuantity();
        BigDecimal unitPrice = resolveUnitPrice(product);
        String cleanRemarks = (remarks != null && !remarks.isBlank())
                ? remarks.trim()
                : getDefaultRemarks();
        String actor = (performedBy != null && !performedBy.isBlank()) ? performedBy : "admin";

        return new StockTransaction(
                product,
                getSupportedType(),
                quantity,
                previousQuantity,
                resultingQuantity,
                unitPrice,
                cleanRemarks,
                actor,
                LocalDateTime.now()
        );
    }

    protected abstract void applyStockChange(Product product, int quantity);

    protected abstract BigDecimal resolveUnitPrice(Product product);

    protected abstract String getDefaultRemarks();
}
