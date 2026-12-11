package com.inventory.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productCode, int availableQuantity, int requestedQuantity) {
        super("Insufficient stock for " + productCode + ": available=" + availableQuantity + ", requested=" + requestedQuantity);
    }
}
