package com.ept.ecommerce.service;

import com.ept.ecommerce.security.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String VALID_SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef0123".getBytes());

    @Test
    void secret_shorter_than_32_bytes_fails_fast_at_startup() {
        String shortSecret = Base64.getEncoder().encodeToString("too-short-key".getBytes());
        JwtService jwtService = new JwtService(shortSecret, 900);
        assertThatThrownBy(jwtService::init).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void secret_not_base64_fails_fast_at_startup() {
        JwtService jwtService = new JwtService("not!!base64!!", 900);
        assertThatThrownBy(jwtService::init).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void token_round_trip_returns_same_subject() {
        JwtService jwtService = new JwtService(VALID_SECRET, 900);
        jwtService.init();

        String token = jwtService.generateToken(42L);
        Long subject = jwtService.parseAndValidate(token);

        assertThat(subject).isEqualTo(42L);
    }

    @Test
    void expired_token_is_rejected() {
        JwtService jwtService = new JwtService(VALID_SECRET, -1); 
        jwtService.init();

        String token = jwtService.generateToken(1L);

        assertThatThrownBy(() -> jwtService.parseAndValidate(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tampered_token_is_rejected() {
        JwtService jwtService = new JwtService(VALID_SECRET, 900);
        jwtService.init();
        String token = jwtService.generateToken(1L) + "tampered";

        assertThatThrownBy(() -> jwtService.parseAndValidate(token))
                .isInstanceOf(JwtException.class);
    }
}
