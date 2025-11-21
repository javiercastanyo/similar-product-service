package com.devtest.similarproduct.infrastructure.adapter;

import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.domain.exception.ProductServiceInternalErrorException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;
import com.devtest.similarproduct.domain.model.valueobject.ProductId;
import com.devtest.similarproduct.domain.model.valueobject.ProductName;
import com.devtest.similarproduct.infrastructure.dto.ExternalProductDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class ProductClientAdapter implements ProductClientPort {

    private static final Logger log = LoggerFactory.getLogger(ProductClientAdapter.class);
    private final WebClient webClient;

    public ProductClientAdapter(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("http://localhost:3001").build();
    }

    @Override
    public List<String> getSimilarProductIdsByProductId(String productId) throws SimilarProductNotFoundException, ProductServiceInternalErrorException {
        try {
            return webClient.get()
                    .uri("/product/{productId}/similarids", productId)
                    .retrieve()
                    .bodyToMono(String[].class)
                    .map(Arrays::asList)
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            throw new SimilarProductNotFoundException(productId);
        } catch (WebClientResponseException ex) {
            throw new ProductServiceInternalErrorException("Error calling external service: " + ex.getStatusCode(), ex);
        }
    }

    @Override
    public Optional<Product> getProductById(String productId) throws ProductServiceInternalErrorException {
        try {
            Product product = webClient.get()
                    .uri("/product/{productId}", productId)
                    .retrieve()
                    .bodyToMono(ExternalProductDetail.class)
                    .map(productDetailExternal -> new Product(
                            new ProductId(productDetailExternal.id()),
                            new ProductName(productDetailExternal.name()),
                            productDetailExternal.price() != null ? java.math.BigDecimal.valueOf(productDetailExternal.price()) : null,
                            productDetailExternal.availability()
                    ))
                    .block();
            return Optional.ofNullable(product);
        } catch (WebClientResponseException.NotFound ex) {
            log.error("Product not found for id {}: {}", productId, ex.getMessage(), ex);
            return Optional.empty();
        } catch (WebClientResponseException ex) {
            log.error("Error calling to external service with productId: {}: {}", productId, ex.getMessage(), ex);
            return Optional.empty();
        }
    }
}
