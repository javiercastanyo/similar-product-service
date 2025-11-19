package com.devtest.similarproduct.application.usecase.impl;

import com.devtest.similarproduct.domain.model.ProductDetail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GetSimilarProductsByIdImplTest {

    @InjectMocks
    GetSimilarProductsByIdImpl getSimilarProductsById;

    @Test
    void shouldReturnSimilarProductsWhenValidIdIsGiven() {
        var productId = "1";
        var response = getSimilarProductsById.execute(productId);

        ProductDetail expected = new ProductDetail("1", "Shirt", BigDecimal.valueOf(9.99), true);

        ProductDetail actual = response.stream()
                .filter(p -> p.getId().equals("1"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected product not found"));

        assertAll(
                () -> assertEquals(expected.getId(), actual.getId(), "Id is not expected"),
                () -> assertEquals(expected.getName(), actual.getName(), "Name is not expected"),
                () -> assertEquals(expected.getPrice(), actual.getPrice(), "Price is not expected"),
                () -> assertEquals(expected.getAvailability(), actual.getAvailability(), "Availibity is not expected")

        );
    }
}