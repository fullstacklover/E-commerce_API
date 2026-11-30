package com.ept.ecommerce.controller;

import com.ept.ecommerce.dto.auth.LoginRequest;
import com.ept.ecommerce.dto.auth.LoginResponse;
import com.ept.ecommerce.dto.auth.RegisterRequest;
import com.ept.ecommerce.dto.user.UserResponse;
import com.ept.ecommerce.service.AuthService;
import com.ept.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Inscription publique et connexion (JWT)")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    @SecurityRequirements 
    @Operation(summary = "Inscrire un compte USER",
            description = "Public. Le role USER est attribue par le serveur. "
                    + "La presence d'un champ 'role' dans le corps entraine 400.")
    public ResponseEntity<UserResponse> register(
            @org.springframework.web.bind.annotation.RequestBody(required = false)
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(schema = @Schema(implementation = RegisterRequest.class)))
            Map<String, Object> body,
            HttpServletRequest request) {
        UserResponse created = userService.register(body == null ? Map.of() : body);
        return ResponseEntity
                .created(URI.create(request.getContextPath() + "/api/users/" + created.id()))
                .body(created);
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Authentifier et emettre un JWT", description = "Public.")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.email(), request.password()));
    }
}
