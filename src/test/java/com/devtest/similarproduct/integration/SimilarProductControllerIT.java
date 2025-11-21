package com.devtest.similarproduct.integration;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.domain.exception.ProductServiceInternalErrorException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;
import com.devtest.similarproduct.domain.model.valueobject.ProductId;
import com.devtest.similarproduct.domain.model.valueobject.ProductName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.when;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SimilarProductControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockitoBean
    private ProductClientPort productClientPort;

    UriBuilder uriBuilder = UriComponentsBuilder.newInstance().path("/product/{productId}/similar");

    @Test
    void shouldReturnListProductDetailWhenProductIdIsValid() {
        var productId = "123";
        var uri = uriBuilder.build(productId).toString();

        var products = Flux.just(
                new Product(new ProductId("33"), new ProductName("Shirt"), BigDecimal.valueOf(9.99), true),
                new Product(new ProductId("44"), new ProductName("Jeans"), BigDecimal.valueOf(15.50), false),
                new Product(new ProductId("55"), new ProductName("Boots"), BigDecimal.valueOf(29.90), true));

        when(productClientPort.getSimilarProductIdsByProductId(productId))
                .thenReturn(List.of("33", "44", "55"));
        when(productClientPort.getProductById("33")).thenReturn(Mono.just(products.toStream().filter(p -> p.getId().value().equals("33")).findFirst().get()));
        when(productClientPort.getProductById("44")).thenReturn(Mono.just(products.toStream().filter(p -> p.getId().value().equals("44")).findFirst().get()));
        when(productClientPort.getProductById("55")).thenReturn(Mono.just(products.toStream().filter(p -> p.getId().value().equals("55")).findFirst().get()));


        ResponseEntity<List<ProductDetail>> response = restTemplate.exchange(
                uri,
                org.springframework.http.HttpMethod.GET,
                null,
                new org.springframework.core.ParameterizedTypeReference<List<ProductDetail>>() {
                }
        );

        var listSimilarProducts = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK),
                () -> assertThat(listSimilarProducts).isNotNull(),
                () -> assertThat(listSimilarProducts).hasSize(3));

        assertAll(
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("33")).findFirst().isPresent()),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("33")).findFirst().get().name()).isEqualTo("Shirt"),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("33")).findFirst().get().price()).isEqualTo(BigDecimal.valueOf(9.99)),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("33")).findFirst().get().availability()).isEqualTo(true)
        );
        assertAll(
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("44")).findFirst().isPresent()),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("44")).findFirst().get().name()).isEqualTo("Jeans"),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("44")).findFirst().get().price()).isEqualTo(BigDecimal.valueOf(15.50)),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("44")).findFirst().get().availability()).isEqualTo(false)
        );
        assertAll(
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("55")).findFirst().isPresent()),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("55")).findFirst().get().name()).isEqualTo("Boots"),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("55")).findFirst().get().price()).isEqualTo(BigDecimal.valueOf(29.90)),
                () -> assertThat(listSimilarProducts.stream().filter(p -> p.id().equals("55")).findFirst().get().availability()).isEqualTo(true)
        );

    }

    @Test
    void shouldReturnBadRequestWhenInvalidProductId() {
        var uri = uriBuilder.build("abc").toString();
        ResponseEntity<String> response =
                restTemplate.getForEntity(uri, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("ProductId must be numeric and contain at least one digit");
    }

    @Test
    void shouldReturnNotFoundWhenProductIdHasNotSimilarProducts() {
        var productId = "999";
        var uri = uriBuilder.build(productId).toString();
        when(productClientPort.getSimilarProductIdsByProductId(productId))
                .thenThrow(new SimilarProductNotFoundException(productId));
        ResponseEntity<String> response =
                restTemplate.getForEntity(uri, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("Product Not found\":\"Product with id 999 not found\"");
    }

    @Test
    void shouldReturnInternalServerExceptiondWhenExtermalServiceProductHasFailed() {
        var productId = "1";
        var uri = uriBuilder.build(productId).toString();
        when(productClientPort.getSimilarProductIdsByProductId(productId))
                .thenThrow(new ProductServiceInternalErrorException(productId, new Throwable("Error calling external service")));
        ResponseEntity<String> response =
                restTemplate.getForEntity(uri, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("Internal Server Error");
    }
}
