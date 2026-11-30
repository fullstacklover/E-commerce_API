package com.ept.ecommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;










@OpenAPIDefinition(
        info = @Info(
                title = "E-commerce_project API",
                version = "1.0.0",
                description = "API REST securisee pour la gestion des produits et des utilisateurs "
                        + "(Spring Boot, PostgreSQL, JWT). TP ISI GL."
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
