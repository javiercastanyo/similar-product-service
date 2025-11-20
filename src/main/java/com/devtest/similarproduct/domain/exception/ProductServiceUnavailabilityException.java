package com.devtest.similarproduct.domain.exception;

public class ProductServiceUnavailabilityException extends RuntimeException{

    public ProductServiceUnavailabilityException(String message, Throwable cause) {
        super(message, cause);
    }
}
