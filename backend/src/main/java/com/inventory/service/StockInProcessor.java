package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.entity.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Concrete processor for incoming inventory (Stock IN).
 * Demonstrates POLYMORPHISM via method overriding.
 */
@Component
public class StockInProcessor extends BaseStockProcessor {

    @Override
    public TransactionType getSupportedType() {
        return TransactionType.IN;
    }

    @Override
    protected void applyStockChange(Product product, int quantity) {
        product.increaseStock(quantity);
    }

    @Override
    protected BigDecimal resolveUnitPrice(Product product) {
        return product.getPurchasePrice();
    }

    @Override
    protected String getDefaultRemarks() {
        return "Stock replenished";
    }
}
