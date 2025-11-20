package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.application.usecase.GetSimilarProductsById;
import com.devtest.similarproduct.domain.exception.ProductDetailNotFoundException;
import com.devtest.similarproduct.domain.model.ProductDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
public class GetSimilarProductsByIdImpl implements GetSimilarProductsById {

    private static final Logger log = LoggerFactory.getLogger(GetSimilarProductsByIdImpl.class);

    private final ProductClientPort productClientPort;

    public GetSimilarProductsByIdImpl(ProductClientPort productClientPort) {
        this.productClientPort = productClientPort;
    }

    @Override
    public List<ProductDetail> execute(String productId) {
        log.info("Get similar products by productId: {}", productId);
        var similarProductsIds = productClientPort.getSimilarProductIdsByProductId(productId);
        log.debug("Similar Products Ids: {}", similarProductsIds);
        return similarProductsIds.stream().flatMap(id -> {
            try {
                return Stream.of(productClientPort.getProductDetailById(id));
            } catch (ProductDetailNotFoundException e) {
                log.error("Product detail not found for id {}: {}", id, e.getMessage(), e);
                return Stream.empty();
            }
        }).toList();
    }
}
