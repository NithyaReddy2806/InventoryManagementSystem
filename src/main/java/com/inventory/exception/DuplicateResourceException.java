package com.inventory.exception;

/**
 * Thrown when attempting to create or update a record with a duplicate unique key
 * (such as product code or supplier email).
 */
public class DuplicateResourceException extends InventoryException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
