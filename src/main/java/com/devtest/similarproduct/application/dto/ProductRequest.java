package com.devtest.similarproduct.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ProductRequest(
                             @NotBlank
                             @Pattern(regexp = "\\d+", message = "ProductId must be numeric and contain at least one digit")
                             String productId) {
}
