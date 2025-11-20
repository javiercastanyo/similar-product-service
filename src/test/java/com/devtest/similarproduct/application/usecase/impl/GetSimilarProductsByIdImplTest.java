package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.domain.exception.ProductDetailNotFoundException;
import com.devtest.similarproduct.domain.exception.ProductServiceUnavailabilityException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import com.devtest.similarproduct.domain.model.ProductDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    String productId;

    @BeforeEach
    void setUp() {
        productId = "1";
    }

    @Nested
    class SuccessTests {

        @Test
        @DisplayName("Should return list empty when not found similar products and valid id is given")
        void shouldReturnLisEmptyWhenNotFoundSimilarProductsAndValidIdIsGiven() {
            //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenReturn(List.of());
            var response = getSimilarProductsById.execute(productId);
            //then
            assertTrue(response.isEmpty(), "Response is not empty");
        }

        @Test
        @DisplayName("Should return similar products when valid id is given")
        void shouldReturnSimilarProductsWhenValidIdIsGiven() {
            //given

            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenReturn(List.of("200", "201", "202"));
            Map<String, ProductDetail> productMap = Map.of(
                    "200", new ProductDetail("200", "Shirt", BigDecimal.valueOf(9.99), true),
                    "201", new ProductDetail("201", "Pants", BigDecimal.valueOf(19.99), true),
                    "202", new ProductDetail("202", "Socks", BigDecimal.valueOf(4.99), false)
            );

            when(productClientPort.getProductDetailById(anyString()))
                    .thenAnswer(invocation -> {
                        String id = invocation.getArgument(0);
                        return productMap.get(id);
                    });

            var response = getSimilarProductsById.execute(productId);

            //then
            assertAll(
                    () -> assertEquals(3, response.size(), "Response size is not expected"),
                    () -> assertEquals(productMap.get("200"), response.stream()
                            .filter(p -> p.getId().equals("200"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with id 200 not found"))),
                    () -> assertEquals(productMap.get("201"), response.stream()
                            .filter(p -> p.getId().equals("201"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with 201 not found"))),
                    () -> assertEquals(productMap.get("202"), response.stream()
                            .filter(p -> p.getId().equals("202"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with 202 not found")))
            );
        }

        @Test
        @DisplayName("Should return SimilarProducts although throw ProductDetailNotFoundException when valid id is given")
        void shouldReturnSimilarProductsAlthoughThrowProductDetailNotFoundExceptionWhenValidIdIsGiven() {
            //given
            var productId = "99";
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenReturn(List.of("200", "201", "202"));

            Map<String, ProductDetail> productMap = Map.of(
                    "200", new ProductDetail("200", "Shirt", BigDecimal.valueOf(9.99), true),
                    "202", new ProductDetail("202", "Socks", BigDecimal.valueOf(4.99), false)
            );

            when(productClientPort.getProductDetailById(anyString()))
                    .thenAnswer(invocation -> {
                        String id = invocation.getArgument(0);
                        if (id.equals("201")) {
                            throw new ProductDetailNotFoundException(id);
                        }
                        return productMap.get(id);
                    });

            var response = getSimilarProductsById.execute(productId);
            //then
            assertAll(
                    () -> assertEquals(2, response.size(), "Response size is not expected"),
                    () -> assertEquals(productMap.get("200"), response.stream()
                            .filter(p -> p.getId().equals("200"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with id 200 not found"))),
                    () -> assertEquals(productMap.get("202"), response.stream()
                            .filter(p -> p.getId().equals("202"))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("Expected product with 202 not found")))
            );
        }

        @Test
        @DisplayName("Should return List Empty although throw ProductDetailNotFoundException when valid id is given")
        void shouldReturnListEmptyAlthoughThrowProductDetailNotFoundExceptionWhenValidIdIsGiven() {
            //given
            var productId = "99";
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenReturn(List.of("201"));
            when(productClientPort.getProductDetailById("201")).thenThrow(new ProductDetailNotFoundException("201"));

            var response = getSimilarProductsById.execute(productId);
            //then
            assertTrue(response.isEmpty(), "Response is not empty");
        }
    }

    @Nested
    class ExceptionTests {
        @Test
        @DisplayName("Should throw SimilarProductNotFoundException when valid id is given and not found similar products")
        void shouldThrowSimilarProductNotFoundExceptionWhenValidIdIsGivenAndNotFoundSimilarProducts() {
            //given
            var productId = "99";
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenThrow(new SimilarProductNotFoundException(productId));
            //then
            assertThrows(SimilarProductNotFoundException.class, () -> getSimilarProductsById.execute(productId));
        }
        @Test
        @DisplayName("Should throw ProducServiceUnavailibityException when service is down in getSimilarProductIds")
        void shouldThrowProducServiceUnavailibityExceptionWhenServiceIsDownInGetSimilarProductIds() {
        //given
            var productId = "99";
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenThrow(new ProductServiceUnavailabilityException("Service is down", null));
            //then
            assertThrows(ProductServiceUnavailabilityException.class, () -> getSimilarProductsById.execute(productId));
        }
        @Test
        @DisplayName("Should throw ProducServiceUnavailibityException when service is down in getProductDetailById")
        void shouldThrowProducServiceUnavailibityExceptionWhenServiceIsDownInGetProductDetailById() {
            //given
            var productId = "99";
            //when
            when(productClientPort.getSimilarProductIdsByProductId(productId)).thenReturn(List.of("200", "201", "202"));
            when(productClientPort.getProductDetailById(anyString()))
                    .thenThrow(new ProductServiceUnavailabilityException("Service is down", null));
            //then
            assertThrows(ProductServiceUnavailabilityException.class, () -> getSimilarProductsById.execute(productId));
        }
    }
}