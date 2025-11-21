package com.devtest.similarproduct.domain.exception;

public class ProductServiceInternalErrorException extends RuntimeException{

    public ProductServiceInternalErrorException(String message, Throwable cause) {
        super(message, cause);
    }
}
