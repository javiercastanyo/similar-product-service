package com.devtest.similarproduct.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record ProductDetail(@NotBlank
                            @Pattern(regexp = "\\d+", message = "ProductId must be numeric and contain at least one digit")
                            String id,
                            @NotBlank String name,
                            BigDecimal price,
                            Boolean availability) {
}
