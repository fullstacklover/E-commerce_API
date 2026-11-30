package com.ept.ecommerce.integration;

import com.ept.ecommerce.entity.Product;
import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.entity.User;
import com.ept.ecommerce.repository.ProductRepository;
import com.ept.ecommerce.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;









@SpringBootTest
@ActiveProfiles("test")
class PostgresPersistenceIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void product_entity_maps_and_persists_with_exact_price() {
        Product product = Product.builder()
                .name("Clavier test")
                .description(null)
                .price(new BigDecimal("12.34"))
                .build();

        Product saved = productRepository.saveAndFlush(product);
        entityManager.clear();

        Product reloaded = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getPrice()).isEqualByComparingTo("12.34");

        productRepository.delete(reloaded);
    }

    @Test
    void database_rejects_duplicate_normalized_email_even_bypassing_service_check() {
        String email = "dbcheck-" + UUID.randomUUID() + "@example.local";

        User first = User.builder()
                .name("First").email(email).passwordHash("hash1").role(Role.USER).build();
        userRepository.saveAndFlush(first);

        User second = User.builder()
                .name("Second").email(email).passwordHash("hash2").role(Role.USER).build();

        assertThatThrownBy(() -> userRepository.saveAndFlush(second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
