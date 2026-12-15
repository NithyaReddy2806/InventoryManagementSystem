package com.inventory.exception;

/**
 * Thrown when a Stock OUT operation requests more units than currently available.
 */
public class InsufficientStockException extends InventoryException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
