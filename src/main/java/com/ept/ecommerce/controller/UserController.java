package com.ept.ecommerce.controller;

import com.ept.ecommerce.dto.user.AdminCreateUserRequest;
import com.ept.ecommerce.dto.user.UserResponse;
import com.ept.ecommerce.dto.user.UserUpdateRequest;
import com.ept.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateurs", description = "Reserve a ADMIN, y compris pour consulter son propre compte")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Lister les utilisateurs (ADMIN)")
    public ResponseEntity<List<UserResponse>> list() {
        return ResponseEntity.ok(userService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un utilisateur (ADMIN)")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Creer un utilisateur et son role (ADMIN)")
    public ResponseEntity<UserResponse> create(@RequestBody AdminCreateUserRequest request,
                                                HttpServletRequest httpRequest) {
        UserResponse created = userService.create(request.name(), request.email(), request.password(), request.role());
        return ResponseEntity
                .created(URI.create(httpRequest.getContextPath() + "/api/users/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur (ADMIN)",
            description = "password est optionnel : omis, le hachage existant est conserve.")
    public ResponseEntity<UserResponse> update(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.update(
                id, request.getName(), request.getEmail(), request.getRole(),
                request.getPassword(), request.isPasswordProvided()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
