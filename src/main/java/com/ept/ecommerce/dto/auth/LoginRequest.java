package com.ept.ecommerce.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "user@example.local") String email,
        @Schema(example = "MotDePasse123") String password
) {
}
