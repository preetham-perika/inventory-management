package com.inventory.model;

/**
 * Categorizes why a product's stock quantity changed.
 */
public enum MovementType {
    INITIAL,
    RESTOCK,
    SALE
}
