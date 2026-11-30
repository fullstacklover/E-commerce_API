package com.ept.ecommerce.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;


public record ProductUpdateRequest(
        @Schema(example = "Clavier") String name,
        @Schema(example = "Clavier mecanique", nullable = true) String description,
        @Schema(example = "34.90") BigDecimal price
) {
}
