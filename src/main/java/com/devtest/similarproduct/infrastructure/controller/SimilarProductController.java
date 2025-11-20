package com.devtest.similarproduct.infrastructure.controller;

import com.devtest.similarproduct.application.dto.ProductDetail;
import com.devtest.similarproduct.application.dto.ProductRequest;
import com.devtest.similarproduct.application.usecase.GetSimilarProductsById;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/product")
public class SimilarProductController {

    private final GetSimilarProductsById getSimilarProductsById;

    public SimilarProductController(GetSimilarProductsById getSimilarProductsById) {
        this.getSimilarProductsById = getSimilarProductsById;
    }

    @Operation(
            summary = "Get similar products",
            description = "Retrieve a list of similar products given a productId"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of similar products returned successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "503", description = "Product Service not available"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{productId}/similar")
    public List<ProductDetail> getSimilarProducts(
            @Parameter(description = "The productId to search similar products for", example = "123")
            @PathVariable
            @Pattern(regexp = "\\d+", message = "ProductId must be numeric and contain at least one digit")
            String productId) {
        return getSimilarProductsById.execute(new ProductRequest(productId));
    }
}
