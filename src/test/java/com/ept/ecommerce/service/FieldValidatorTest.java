package com.ept.ecommerce.service;

import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.validation.FieldValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;





class FieldValidatorTest {

    

    @Test
    void name_trimmed_and_within_bounds_is_valid() {
        Map<String, String> errors = new HashMap<>();
        String result = FieldValidator.validateName("name", "  Clavier  ", errors);
        assertThat(errors).isEmpty();
        assertThat(result).isEqualTo("Clavier");
    }

    @Test
    void name_blank_only_spaces_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateName("name", "   ", errors);
        assertThat(errors).containsKey("name");
    }

    @Test
    void name_one_char_after_trim_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateName("name", " a ", errors);
        assertThat(errors).containsKey("name");
    }

    @Test
    void name_101_chars_after_trim_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateName("name", "a".repeat(101), errors);
        assertThat(errors).containsKey("name");
    }

    @Test
    void name_100_chars_is_valid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateName("name", "a".repeat(100), errors);
        assertThat(errors).isEmpty();
    }

    

    @Test
    void email_is_trimmed_and_lowercased() {
        Map<String, String> errors = new HashMap<>();
        String result = FieldValidator.validateEmail("  Awa.DIOP@Example.LOCAL ", errors);
        assertThat(errors).isEmpty();
        assertThat(result).isEqualTo("awa.diop@example.local");
    }

    @Test
    void email_invalid_format_is_rejected() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateEmail("not-an-email", errors);
        assertThat(errors).containsKey("email");
    }

    @Test
    void email_too_long_is_rejected() {
        String local = "a".repeat(250);
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateEmail(local + "@a.co", errors);
        assertThat(errors).containsKey("email");
    }

    

    @Test
    void password_7_chars_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePasswordRequired("1234567", errors);
        assertThat(errors).containsKey("password");
    }

    @Test
    void password_8_chars_is_valid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePasswordRequired("12345678", errors);
        assertThat(errors).isEmpty();
    }

    @Test
    void password_73_chars_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePasswordRequired("a".repeat(73), errors);
        assertThat(errors).containsKey("password");
    }

    @Test
    void password_72_chars_is_valid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePasswordRequired("a".repeat(72), errors);
        assertThat(errors).isEmpty();
    }

    @Test
    void password_content_with_spaces_is_preserved() {
        Map<String, String> errors = new HashMap<>();
        String result = FieldValidator.validatePasswordRequired("  secret ", errors);
        assertThat(result).isEqualTo("  secret ");
    }

    @Test
    void password_optional_null_is_accepted() {
        Map<String, String> errors = new HashMap<>();
        String result = FieldValidator.validatePasswordOptional(null, errors);
        assertThat(errors).isEmpty();
        assertThat(result).isNull();
    }

    

    @Test
    void role_unknown_value_is_rejected() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateRole("SUPERADMIN", errors);
        assertThat(errors).containsKey("role");
    }

    @Test
    void role_valid_value_is_accepted() {
        Map<String, String> errors = new HashMap<>();
        Role role = FieldValidator.validateRole("ADMIN", errors);
        assertThat(errors).isEmpty();
        assertThat(role).isEqualTo(Role.ADMIN);
    }

    

    @Test
    void description_1000_chars_is_valid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateDescription("a".repeat(1000), errors);
        assertThat(errors).isEmpty();
    }

    @Test
    void description_1001_chars_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validateDescription("a".repeat(1001), errors);
        assertThat(errors).containsKey("description");
    }

    

    @Test
    void price_valid_values() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePrice(new BigDecimal("0.01"), errors);
        FieldValidator.validatePrice(new BigDecimal("1"), errors);
        FieldValidator.validatePrice(new BigDecimal("12.34"), errors);
        assertThat(errors).isEmpty();
    }

    @Test
    void price_zero_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePrice(BigDecimal.ZERO, errors);
        assertThat(errors).containsKey("price");
    }

    @Test
    void price_negative_is_invalid() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePrice(new BigDecimal("-1"), errors);
        assertThat(errors).containsKey("price");
    }

    @Test
    void price_with_three_decimals_is_rejected_not_rounded() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePrice(new BigDecimal("1.234"), errors);
        assertThat(errors).containsKey("price");
    }

    @Test
    void price_1_230_is_rejected() {
        Map<String, String> errors = new HashMap<>();
        FieldValidator.validatePrice(new BigDecimal("1.230"), errors);
        assertThat(errors).containsKey("price");
    }
}
