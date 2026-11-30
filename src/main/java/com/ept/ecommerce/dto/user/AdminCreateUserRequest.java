package com.ept.ecommerce.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;


public record AdminCreateUserRequest(
        @Schema(example = "Awa Diop") String name,
        @Schema(example = "awa.diop@example.local") String email,
        @Schema(example = "MotDePasse123") String password,
        @Schema(example = "USER") String role
) {
}
