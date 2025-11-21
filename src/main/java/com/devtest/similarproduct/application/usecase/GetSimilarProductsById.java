package com.devtest.similarproduct.application.usecase;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.dto.ProductRequest;
import reactor.core.publisher.Flux;

public interface GetSimilarProductsById {

    Flux<ProductDetail> execute(ProductRequest productRequest);
}
