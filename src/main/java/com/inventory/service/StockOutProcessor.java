package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.entity.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Concrete processor for outgoing inventory (Stock OUT).
 * Demonstrates POLYMORPHISM via method overriding and enforces stock availability.
 */
@Component
public class StockOutProcessor extends BaseStockProcessor {

    @Override
    public TransactionType getSupportedType() {
        return TransactionType.OUT;
    }

    @Override
    protected void applyStockChange(Product product, int quantity) {
        product.decreaseStock(quantity);
    }

    @Override
    protected BigDecimal resolveUnitPrice(Product product) {
        return product.getSellingPrice();
    }

    @Override
    protected String getDefaultRemarks() {
        return "Stock dispatched / issued";
    }
}
