package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.dto.ProductRequest;
import com.devtest.similarproduct.application.exception.ProductRequestValidationException;
import com.devtest.similarproduct.application.mapper.ProductMapper;
import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.application.usecase.GetSimilarProductsById;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class GetSimilarProductsByIdImpl implements GetSimilarProductsById {

    private static final Logger log = LoggerFactory.getLogger(GetSimilarProductsByIdImpl.class);

    private final ProductClientPort productClientPort;

    public GetSimilarProductsByIdImpl(ProductClientPort productClientPort) {
        this.productClientPort = productClientPort;
    }

    @Override
    public List<ProductDetail> execute(ProductRequest productRequest) {
        assertProductRequest(productRequest);
        log.info("Get similar products by productId: {}", productRequest.productId());
        var similarProductsIds = productClientPort.getSimilarProductIdsByProductId(productRequest.productId());
        log.debug("Similar Products Ids: {}", similarProductsIds);
        return similarProductsIds.stream().map(id -> {
            return productClientPort.getProductById(id).map(ProductMapper::toProductDetail).orElse(null);
        }).filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new)).stream().toList();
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
