package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.usecase.GetSimilarProductsById;
import com.devtest.similarproduct.domain.model.ProductDetail;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GetSimilarProductsByIdImpl implements GetSimilarProductsById {

    public GetSimilarProductsByIdImpl() {
    }

    @Override
    public List<ProductDetail> execute(String productId) {
        return List.of(new ProductDetail("1", "Shirt", BigDecimal.valueOf(9.99), true));
    }
}
