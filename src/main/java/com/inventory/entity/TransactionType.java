package com.inventory.entity;

/**
 * Represents the direction of a stock movement transaction.
 */
public enum TransactionType {
    IN("Stock IN"),
    OUT("Stock OUT");

    private final String displayLabel;

    TransactionType(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }
}
