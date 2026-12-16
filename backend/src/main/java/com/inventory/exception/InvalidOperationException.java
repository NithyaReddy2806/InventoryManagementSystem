package com.inventory.exception;

/**
 * Thrown when an operation violates business constraints (e.g., deleting a supplier
 * that still has assigned products or entering invalid quantities).
 */
public class InvalidOperationException extends InventoryException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
