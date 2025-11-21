package com.devtest.similarproduct.infrastructure.controller;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.dto.ProductRequest;
import com.devtest.similarproduct.application.usecase.GetSimilarProductsById;
import com.devtest.similarproduct.domain.exception.ProductServiceInternalErrorException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;


@WebMvcTest(controllers = SimilarProductController.class)
@AutoConfigureWebTestClient
class SimilarProductControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private GetSimilarProductsById getSimilarProductsById;

    UriBuilder uriBuilder = UriComponentsBuilder.newInstance().path("/product/{productId}/similar");


    @Test
    void shouldReturnListProductDetailWhenProductIdIsValid() throws Exception {
        var uri = uriBuilder.build("123").toString();
        Flux<ProductDetail> products = Flux.just(
                new ProductDetail("1", "Shirt", BigDecimal.valueOf(29.99), true),
                new ProductDetail("2", "Jeans", BigDecimal.valueOf(15.50), false)
        );

        when(getSimilarProductsById.execute(new ProductRequest("123")))
                .thenReturn(products);

        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductDetail.class)
                .hasSize(2)
                .contains(
                        new ProductDetail("1", "Shirt", BigDecimal.valueOf(29.99), true),
                        new ProductDetail("2", "Jeans", BigDecimal.valueOf(15.50), false)
                );
    }

    @Test
    void shouldReturnBadRequestWhenProductIdIsNotNumeric() throws Exception {
        var uri = uriBuilder.build("abc").toString();
        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(String.class)
                .consumeWith(response ->
                        assertTrue(response.getResponseBody().contains("ProductId must be numeric")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {""})
    void shouldReturnIsNotFoundWhenProductIdIsNullOrEmpty(String productId) throws Exception {
        var uri = uriBuilder.build(productId).toString();
        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldReturnSimilarProductNotFound_thenReturns404() throws Exception {
        var uri = uriBuilder.build("999").toString();
        when(getSimilarProductsById.execute(new ProductRequest("999")))
                .thenThrow(new SimilarProductNotFoundException("999"));

        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(String.class)
                .consumeWith(response ->
                        assertTrue(response.getResponseBody().contains("Product Not found")));
    }

    @Test
    void shouldReturnProductServiceInteralErrorException_thenReturns500() throws Exception {
        var uri = uriBuilder.build("888").toString();
        when(getSimilarProductsById.execute(new ProductRequest("888")))
                .thenThrow(new ProductServiceInternalErrorException("Internal server error", new Throwable("Service down")));

        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().is5xxServerError();

    }
}
