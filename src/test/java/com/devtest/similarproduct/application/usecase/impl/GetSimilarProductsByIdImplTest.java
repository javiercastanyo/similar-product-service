package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.application.port.ProductClientPort;
import com.devtest.similarproduct.domain.model.ProductDetail;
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

    @Test
    void shouldReturnSimilarProductsWhenValidIdIsGiven() {
        //given
        var productId = "1";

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

        assertAll(
                ()-> assertEquals(3, response.size(), "Response size is not expected"),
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
}