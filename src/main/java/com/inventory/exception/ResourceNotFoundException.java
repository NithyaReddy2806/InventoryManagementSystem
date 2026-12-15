package com.inventory.exception;

/**
 * Thrown when a requested entity (Product, Supplier, User) cannot be found.
 */
public class ResourceNotFoundException extends InventoryException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
