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
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.core.StringContains.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = SimilarProductController.class)
class SimilarProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetSimilarProductsById getSimilarProductsById;

    UriBuilder uriBuilder = UriComponentsBuilder.newInstance().path("/product/{productId}/similar");


    @Test
    void shouldReturnListProductDetailWhenProductIdIsValid() throws Exception {
        var uri = uriBuilder.build("123").toString();
        List<ProductDetail> products = List.of(
                new ProductDetail("1", "Shirt", BigDecimal.valueOf(29.99), true),
                new ProductDetail("2", "Jeans", BigDecimal.valueOf(15.50), false)
        );
        when(getSimilarProductsById.execute(new ProductRequest("123")))
                .thenReturn(products);

        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].name").value("Shirt"))
                .andExpect(jsonPath("$[0].price").value(29.99))
                .andExpect(jsonPath("$[0].availability").value(true))
                .andExpect(jsonPath("$[1].id").value("2"))
                .andExpect(jsonPath("$[1].name").value("Jeans"))
                .andExpect(jsonPath("$[1].price").value(15.50))
                .andExpect(jsonPath("$[1].availability").value(false));
    }

    @Test
    void shouldReturnBadRequestWhenProductIdIsNotNumeric() throws Exception {
        var uri = uriBuilder.build("abc").toString();
        mockMvc.perform(get(uri))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("ProductId must be numeric")));
    }
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {""})
    void shouldReturnBadRequestWhenProductIdIsNullOrEmpty(String productId) throws Exception {
        var uri = uriBuilder.build(productId).toString();
        mockMvc.perform(get(uri))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnSimilarProductNotFound_thenReturns404() throws Exception {
        var uri = uriBuilder.build("999").toString();
        when(getSimilarProductsById.execute(new ProductRequest("999")))
                .thenThrow(new SimilarProductNotFoundException("999"));

        mockMvc.perform(get(uri))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnProductServiceInteralErrorException_thenReturns500() throws Exception {
        var uri = uriBuilder.build("888").toString();
        when(getSimilarProductsById.execute(new ProductRequest("888")))
                .thenThrow(new ProductServiceInternalErrorException("Internal server error", new Throwable("Service down")));

        mockMvc.perform(get(uri))
                .andExpect(status().isInternalServerError());
    }
}
