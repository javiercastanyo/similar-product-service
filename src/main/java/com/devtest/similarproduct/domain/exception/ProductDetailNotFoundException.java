package com.devtest.similarproduct.domain.exception;

public class ProductDetailNotFoundException extends RuntimeException {

    public ProductDetailNotFoundException(String productId) {
        super("Product not found with id: " + productId);
    }
}
