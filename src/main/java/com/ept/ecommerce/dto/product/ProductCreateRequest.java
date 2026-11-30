package com.ept.ecommerce.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record ProductCreateRequest(
        @Schema(example = "Clavier") String name,
        @Schema(example = "Clavier mecanique", nullable = true) String description,
        @Schema(example = "29.99") BigDecimal price
) {
}
