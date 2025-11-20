package com.devtest.similarproduct.infrastructure.adapter;

import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.domain.exception.ProductDetailNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceUnavailabilityException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;
import com.devtest.similarproduct.domain.model.valueobject.ProductId;
import com.devtest.similarproduct.domain.model.valueobject.ProductName;
import com.devtest.similarproduct.infrastructure.dto.ExternalProductDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Arrays;
import java.util.List;

@Component
public class ProductClientAdapter implements ProductClientPort {

    private final WebClient webClient;

    public ProductClientAdapter(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("http://localhost:3001").build();
    }

    @Override
    public List<String> getSimilarProductIdsByProductId(String productId) throws SimilarProductNotFoundException, ProductServiceUnavailabilityException {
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
            throw new ProductServiceUnavailabilityException("Error calling external service: " + ex.getStatusCode(), ex);
        }
    }

    @Override
    public Product getProductById(String productId) throws ProductDetailNotFoundException, ProductServiceUnavailabilityException {
        try {
            return webClient.get()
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
        } catch (WebClientResponseException.NotFound ex) {
            throw new ProductDetailNotFoundException(productId);
        } catch (WebClientResponseException ex) {
            throw new ProductServiceUnavailabilityException("Error calling external service: " + ex.getStatusCode(), ex);
        }
    }
}
