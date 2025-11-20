package com.devtest.similarproduct.application.exception;

public class ProductRequestValidationException extends RuntimeException {
    public ProductRequestValidationException(String message) {
        super(message);
    }
}
