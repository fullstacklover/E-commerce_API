package com.ept.ecommerce.controller;

import com.ept.ecommerce.dto.product.ProductCreateRequest;
import com.ept.ecommerce.dto.product.ProductResponse;
import com.ept.ecommerce.dto.product.ProductUpdateRequest;
import com.ept.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Produits", description = "Consultation ouverte a USER et ADMIN ; ecriture reservee a ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Lister les produits")
    public ResponseEntity<List<ProductResponse>> list() {
        return ResponseEntity.ok(productService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un produit")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Creer un produit (ADMIN)")
    public ResponseEntity<ProductResponse> create(@RequestBody ProductCreateRequest request,
                                                   HttpServletRequest httpRequest) {
        ProductResponse created = productService.create(request.name(), request.description(), request.price());
        return ResponseEntity
                .created(URI.create(httpRequest.getContextPath() + "/api/products/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un produit (ADMIN)")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id,
                                                   @RequestBody ProductUpdateRequest request) {
        return ResponseEntity.ok(productService.update(id, request.name(), request.description(), request.price()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un produit (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
