package com.devtest.similarproduct.domain.model.valueobject;

import com.devtest.similarproduct.domain.exception.ProductArgumentException;

public record ProductId(String value) {

    public ProductId {
        if (value == null || value.trim().isEmpty()) {
            throw new ProductArgumentException("ProductId must not be blank");
        }
        if (!value.matches("\\d+")) {
            throw new ProductArgumentException("ProductId must be numeric and contain at least one digit");
        }
    }
}
