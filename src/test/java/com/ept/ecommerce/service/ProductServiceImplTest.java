package com.ept.ecommerce.service;

import com.ept.ecommerce.entity.Product;
import com.ept.ecommerce.exception.FieldValidationException;
import com.ept.ecommerce.exception.ResourceNotFoundException;
import com.ept.ecommerce.repository.ProductRepository;
import com.ept.ecommerce.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ProductServiceImplTest {

    private ProductRepository productRepository;
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productRepository = Mockito.mock(ProductRepository.class);
        productService = new ProductServiceImpl(productRepository);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            if (p.getId() == null) {
                p.setId(1L);
            }
            return p;
        });
    }

    @Test
    void create_valid_product_is_saved_with_exact_price() {
        var response = productService.create("Clavier", "Clavier mecanique", new BigDecimal("29.99"));
        assertThat(response.price()).isEqualByComparingTo("29.99");
        assertThat(response.name()).isEqualTo("Clavier");
    }

    @Test
    void create_with_invalid_price_scale_is_rejected() {
        assertThatThrownBy(() -> productService.create("Clavier", null, new BigDecimal("1.230")))
                .isInstanceOf(FieldValidationException.class);
    }

    @Test
    void create_with_negative_price_is_rejected() {
        assertThatThrownBy(() -> productService.create("Clavier", null, new BigDecimal("-5")))
                .isInstanceOf(FieldValidationException.class);
    }

    @Test
    void update_unknown_product_throws_not_found() {
        when(productRepository.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.update(42L, "Clavier", null, BigDecimal.ONE))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void description_is_never_truncated_only_rejected_over_1000() {
        String longDescription = "a".repeat(1001);
        assertThatThrownBy(() -> productService.create("Clavier", longDescription, BigDecimal.ONE))
                .isInstanceOf(FieldValidationException.class);
    }
}
