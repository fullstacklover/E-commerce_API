package com.ept.ecommerce.service;

import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.entity.User;
import com.ept.ecommerce.exception.EmailAlreadyExistsException;
import com.ept.ecommerce.exception.FieldValidationException;
import com.ept.ecommerce.exception.ResourceNotFoundException;
import com.ept.ecommerce.repository.UserRepository;
import com.ept.ecommerce.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


class UserServiceImplTest {

    private UserRepository userRepository;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository, new BCryptPasswordEncoder());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            if (u.getId() == null) {
                u.setId(1L);
            }
            return u;
        });
    }

    @Test
    void register_with_role_key_present_is_rejected_even_if_null() {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("name", "Awa Diop");
        body.put("email", "awa@example.local");
        body.put("password", "password123");
        body.put("role", null);

        assertThatThrownBy(() -> userService.register(body))
                .isInstanceOf(FieldValidationException.class);
    }

    @Test
    void register_valid_forces_user_role() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        Map<String, Object> body = Map.of(
                "name", "Awa Diop",
                "email", "Awa@Example.LOCAL",
                "password", "password123");

        var response = userService.register(body);

        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.email()).isEqualTo("awa@example.local");
    }

    @Test
    void register_duplicate_email_is_conflict() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        Map<String, Object> body = Map.of(
                "name", "Awa Diop",
                "email", "awa@example.local",
                "password", "password123");

        assertThatThrownBy(() -> userService.register(body))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void update_keeps_existing_hash_when_password_omitted() {
        User existing = User.builder()
                .id(5L).name("Old").email("old@example.local")
                .passwordHash("EXISTING_HASH").role(Role.USER).build();
        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        userService.update(5L, "New Name", "old@example.local", "USER", null);

        assertThat(existing.getPasswordHash()).isEqualTo("EXISTING_HASH");
        assertThat(existing.getName()).isEqualTo("New Name");
    }

    @Test
    void update_rejects_explicit_null_password_when_field_is_present() {
        User existing = User.builder()
                .id(5L).name("Old").email("old@example.local")
                .passwordHash("EXISTING_HASH").role(Role.USER).build();
        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> userService.update(
                5L, "New Name", "old@example.local", "USER", null, true))
                .isInstanceOf(FieldValidationException.class);

        assertThat(existing.getPasswordHash()).isEqualTo("EXISTING_HASH");
        assertThat(existing.getName()).isEqualTo("Old");
    }

    @Test
    void update_unknown_user_throws_not_found() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(99L, "A", "a@b.co", "USER", null))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_can_keep_own_email() {
        User existing = User.builder()
                .id(5L).name("Old").email("same@example.local")
                .passwordHash("H").role(Role.USER).build();
        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));
        
        
        when(userRepository.existsByEmail("same@example.local")).thenReturn(true);

        var response = userService.update(5L, "Old", "same@example.local", "USER", null);

        assertThat(response.email()).isEqualTo("same@example.local");
    }
}
