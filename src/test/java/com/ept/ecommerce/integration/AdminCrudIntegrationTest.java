package com.ept.ecommerce.integration;

import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.entity.User;
import com.ept.ecommerce.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;









@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setUpAdmin() throws Exception {
        String adminEmail = "admin-" + UUID.randomUUID() + "@example.local";
        String adminPassword = "adminPassword1";

        User admin = User.builder()
                .name("Admin Test")
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);

        var loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", adminEmail, "password", adminPassword))))
                .andExpect(status().isOk())
                .andReturn();

        adminToken = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    @Test
    void product_full_crud_lifecycle() throws Exception {
        var createResult = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "Clavier", "description", "Mecanique", "price", 29.99))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();

        long id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/products/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clavier"));

        mockMvc.perform(put("/api/products/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "Clavier Pro", "price", 39.90))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clavier Pro"));

        mockMvc.perform(delete("/api/products/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(delete("/api/products/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void product_get_with_malformed_id_returns_400() throws Exception {
        mockMvc.perform(get("/api/products/not-a-number").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void product_create_with_invalid_price_returns_400_with_field_errors() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(Map.of("name", "X", "price", -1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    void admin_create_user_with_role_and_conflict_on_duplicate_email() throws Exception {
        String email = "dup-" + UUID.randomUUID() + "@example.local";
        var body = Map.of("name", "Dup User", "email", email, "password", "password123", "role", "USER");

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void user_update_can_keep_own_email_but_not_another_users_email() throws Exception {
        String emailA = "a-" + UUID.randomUUID() + "@example.local";
        String emailB = "b-" + UUID.randomUUID() + "@example.local";

        long idA = createUser(emailA);
        createUser(emailB);

        
        mockMvc.perform(put("/api/users/" + idA)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "A Renamed", "email", emailA, "role", "USER"))))
                .andExpect(status().isOk());

        
        mockMvc.perform(put("/api/users/" + idA)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "A Renamed", "email", emailB, "role", "USER"))))
                .andExpect(status().isConflict());
    }

    private long createUser(String email) throws Exception {
        var result = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "User", "email", email, "password", "password123", "role", "USER"))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
