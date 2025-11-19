package com.devtest.similarproduct.application.usecase;

import com.devtest.similarproduct.domain.model.ProductDetail;

import java.util.List;

public interface GetSimilarProductsById {

    List<ProductDetail> execute(String productId);
}
