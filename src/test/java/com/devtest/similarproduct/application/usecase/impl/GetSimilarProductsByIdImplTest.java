package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.dto.ProductRequest;
import com.devtest.similarproduct.application.exception.ProductRequestValidationException;
import com.devtest.similarproduct.application.mapper.ProductMapper;
import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.domain.exception.ProductDetailNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceUnavailabilityException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.Product;
import com.devtest.similarproduct.domain.model.valueobject.ProductId;
import com.devtest.similarproduct.domain.model.valueobject.ProductName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetSimilarProductsByIdImplTest {

    @Mock
    ProductClientPort productClientPort;

    @InjectMocks
    GetSimilarProductsByIdImpl getSimilarProductsById;

    ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        productRequest = new ProductRequest("1");
    }

    @Nested
    class SuccessTests {

        @Test
        @DisplayName("Should return list empty when not found similar products and valid id is given")
        void shouldReturnLisEmptyWhenNotFoundSimilarProductsAndValidIdIsGiven() {
            //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenReturn(List.of());
            var response = getSimilarProductsById.execute(productRequest);
            //then
            assertTrue(response.isEmpty(), "Response is not empty");
        }

        @Test
        @DisplayName("Should return similar products when valid id is given")
        void shouldReturnSimilarProductsWhenValidIdIsGiven() {
            //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenReturn(List.of("200", "201", "202"));
            Map<String, Product> productMap = Map.of(
                    "200", new Product(new ProductId("200"), new ProductName("Shirt"), BigDecimal.valueOf(9.99), true),
                    "201", new Product(new ProductId("201"), new ProductName("Pants"), BigDecimal.valueOf(19.99), true),
                    "202", new Product(new ProductId("202"), new ProductName("Socks"), BigDecimal.valueOf(4.99), false)
            );

            when(productClientPort.getProductById(anyString()))
                    .thenAnswer(invocation -> {
                        String id = invocation.getArgument(0);
                        return productMap.get(id);
                    });

            var response = getSimilarProductsById.execute(productRequest);

            //then
            assertAll(
                    () -> assertEquals(3, response.size(), "Response size is not expected"),
                    () -> assertEquals(ProductMapper.toProductDetail(productMap.get("200")), response.stream()
                            .filter(p -> p.id().equals("200"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with id 200 not found"))),
                    () -> assertEquals(ProductMapper.toProductDetail(productMap.get("201")), response.stream()
                            .filter(p -> p.id().equals("201"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with 201 not found"))),
                    () -> assertEquals(ProductMapper.toProductDetail(productMap.get("202")), response.stream()
                            .filter(p -> p.id().equals("202"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with 202 not found")))
            );
        }

        @Test
        @DisplayName("Should return SimilarProducts although throw ProductDetailNotFoundException when valid id is given")
        void shouldReturnSimilarProductsAlthoughThrowProductDetailNotFoundExceptionWhenValidIdIsGiven() {
            //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenReturn(List.of("200", "201", "202"));

            Map<String, Product> productMap = Map.of(
                    "200", new Product(new ProductId("200"), new ProductName("Shirt"), BigDecimal.valueOf(9.99), true),
                    "202", new Product(new ProductId("202"), new ProductName("Socks"), BigDecimal.valueOf(4.99), false)
            );

            when(productClientPort.getProductById(anyString()))
                    .thenAnswer(invocation -> {
                        String id = invocation.getArgument(0);
                        if (id.equals("201")) {
                            throw new ProductDetailNotFoundException(id);
                        }
                        return productMap.get(id);
                    });

            var response = getSimilarProductsById.execute(productRequest);
            //then
            assertAll(
                    () -> assertEquals(2, response.size(), "Response size is not expected"),
                    () -> assertEquals(ProductMapper.toProductDetail(productMap.get("200")), response.stream()
                            .filter(p -> p.id().equals("200"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with id 200 not found"))),
                    () -> assertEquals(ProductMapper.toProductDetail(productMap.get("202")), response.stream()
                            .filter(p -> p.id().equals("202"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with 202 not found")))
            );
        }

        @Test
        @DisplayName("Should return List Empty although throw ProductDetailNotFoundException when valid id is given")
        void shouldReturnListEmptyAlthoughThrowProductDetailNotFoundExceptionWhenValidIdIsGiven() {
            //given
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenReturn(List.of("201"));
            when(productClientPort.getProductById("201")).thenThrow(new ProductDetailNotFoundException("201"));

            var response = getSimilarProductsById.execute(productRequest);
            //then
            assertTrue(response.isEmpty(), "Response is not empty");
        }
    }

    @Nested
    class ExceptionTests {

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"   ", ""})
        @DisplayName("Should throw ProductRequestValidationException when id is null or empty")
        void shouldThrowProductRequestValidationExceptionWhenIdIsNullOrEmptyOrNotNumeric(String productId) {
            ProductRequest request = new ProductRequest(productId);
            var ex = assertThrows(ProductRequestValidationException.class, () -> getSimilarProductsById.execute(request));
            assertEquals("ProductId must not be null or empty", ex.getMessage());
        }
        @ParameterizedTest
        @ValueSource(strings = {"abc", " abc "})
        @DisplayName("Should throw ProductRequestValidationException when id is not numeric")
        void shouldThrowProductRequestValidationExceptionWhenIdIsNotNumeric(String productId) {
            ProductRequest request = new ProductRequest(productId);
            var ex = assertThrows(ProductRequestValidationException.class, () -> getSimilarProductsById.execute(request));
            assertEquals("ProductId must be numeric and contain at least one digit", ex.getMessage());
        }

        @Test
        @DisplayName("Should throw SimilarProductNotFoundException when valid id is given and not found similar products")
        void shouldThrowSimilarProductNotFoundExceptionWhenValidIdIsGivenAndNotFoundSimilarProducts() {
            //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenThrow(new SimilarProductNotFoundException(productRequest.productId()));
            //then
            assertThrows(SimilarProductNotFoundException.class, () -> getSimilarProductsById.execute(productRequest));
        }
        @Test
        @DisplayName("Should throw ProducServiceUnavailibityException when service is down in getSimilarProductIds")
        void shouldThrowProducServiceUnavailibityExceptionWhenServiceIsDownInGetSimilarProductIds() {
        //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenThrow(new ProductServiceUnavailabilityException("Service is down", null));
            //then
            assertThrows(ProductServiceUnavailabilityException.class, () -> getSimilarProductsById.execute(productRequest));
        }
        @Test
        @DisplayName("Should throw ProducServiceUnavailibityException when service is down in getProductDetailById")
        void shouldThrowProducServiceUnavailibityExceptionWhenServiceIsDownInGetProductDetailById() {
            //given
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productRequest.productId())).thenReturn(List.of("200", "201", "202"));
            when(productClientPort.getProductById(anyString()))
                    .thenThrow(new ProductServiceUnavailabilityException("Service is down", null));
            //then
            assertThrows(ProductServiceUnavailabilityException.class, () -> getSimilarProductsById.execute(productRequest));
        }
    }
}