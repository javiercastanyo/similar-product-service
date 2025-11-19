package com.devtest.similarproduct.domain.exception;

public class SimilarProductNotFoundException extends RuntimeException {

    public SimilarProductNotFoundException(String productId) {
        super("Product with id " + productId + " not found");
    }

}
