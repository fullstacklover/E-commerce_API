package com.ept.ecommerce.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;






@Schema(description = "Inscription publique : le role USER est attribue automatiquement. "
        + "Tout champ 'role' present dans le corps entraine une erreur 400.")
public record RegisterRequest(
        @Schema(example = "Awa Diop") String name,
        @Schema(example = "awa.diop@example.local") String email,
        @Schema(example = "MotDePasse123") String password
) {
}
