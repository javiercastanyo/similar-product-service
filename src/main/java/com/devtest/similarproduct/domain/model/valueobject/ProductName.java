package com.devtest.similarproduct.domain.model.valueobject;

import com.devtest.similarproduct.domain.exception.ProductArgumentException;

public record ProductName(String value) {

    public ProductName {
        if (value == null || value.isEmpty()) {
            throw new ProductArgumentException("Product name must have at least one character");
        }
    }
}
