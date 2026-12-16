package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.TransactionType;

/**
 * Abstraction for processing stock movements.
 * Demonstrates Java ABSTRACTION and POLYMORPHISM: callers interact with this
 * interface without coupling to concrete Stock IN vs Stock OUT rules.
 */
public interface StockTransactionProcessor {

    TransactionType getSupportedType();

    StockTransaction process(Product product, int quantity, String remarks, String performedBy);
}
