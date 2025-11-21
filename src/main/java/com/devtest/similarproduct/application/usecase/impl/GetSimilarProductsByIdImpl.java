package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.dto.ProductRequest;
import com.devtest.similarproduct.application.exception.ProductRequestValidationException;
import com.devtest.similarproduct.application.mapper.ProductMapper;
import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.application.usecase.GetSimilarProductsById;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class GetSimilarProductsByIdImpl implements GetSimilarProductsById {

    private static final Logger log = LoggerFactory.getLogger(GetSimilarProductsByIdImpl.class);

    private final ProductClientPort productClientPort;

    public GetSimilarProductsByIdImpl(ProductClientPort productClientPort) {
        this.productClientPort = productClientPort;
    }

    @Cacheable(cacheNames = "similarProducts", key = "#productRequest.productId()")
    @Override
    public Flux<ProductDetail> execute(ProductRequest productRequest) {
        assertProductRequest(productRequest);
        log.info("Get similar products by productId: {}", productRequest.productId());
        var similarProductsIds = productClientPort.getSimilarProductIdsByProductId(productRequest.productId());
        log.debug("Similar Products Ids: {}", similarProductsIds);

        return Flux.fromIterable(similarProductsIds)
                .flatMap(id -> productClientPort.getProductById(id)
                        .map(ProductMapper::toProductDetail)
                        .doOnError(e -> log.error("Error fetching product {}: {}", id, e.getMessage()))
                        .onErrorResume(ex -> Mono.empty())
                )
                .distinct(ProductDetail::id);
    }

    private void assertProductRequest(ProductRequest productRequest) {
        if (productRequest.productId() == null || productRequest.productId().trim().isEmpty()) {
            throw new ProductRequestValidationException("ProductId must not be null or empty");
        }
        if (!productRequest.productId().matches("\\d+")) {
            throw new ProductRequestValidationException("ProductId must be numeric and contain at least one digit");
        }
    }
}
