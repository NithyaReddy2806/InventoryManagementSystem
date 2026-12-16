package com.inventory.exception;

/**
 * Base runtime exception for domain and business-rule errors in the inventory system.
 * Demonstrates Java INHERITANCE in a custom exception hierarchy.
 */
public class InventoryException extends RuntimeException {

    public InventoryException(String message) {
        super(message);
    }

    public InventoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
