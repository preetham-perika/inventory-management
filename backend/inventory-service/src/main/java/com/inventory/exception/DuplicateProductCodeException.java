package com.inventory.exception;

public class DuplicateProductCodeException extends RuntimeException {
    public DuplicateProductCodeException(String productCode) {
        super("Product already exists with code: " + productCode);
    }
}
