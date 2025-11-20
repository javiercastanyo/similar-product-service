package com.devtest.similarproduct.domain.exception;

public class ProductServiceUnavailableException extends RuntimeException{

    public ProductServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
