package com.devtest.similarproduct.application.mapper;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.domain.model.Product;

public class ProductMapper {

    public static ProductDetail toProductDetail(Product product) {
        return new ProductDetail(
                product.getId().value(),
                product.getName().value(),
                product.getPrice(),
                product.getAvailability()
        );
    }
}
