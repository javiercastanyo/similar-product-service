package com.devtest.similarproduct.application.usecase;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.dto.ProductRequest;

import java.util.List;

public interface GetSimilarProductsById {

    List<ProductDetail> execute(ProductRequest productRequest);
}
