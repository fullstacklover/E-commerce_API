package com.ept.ecommerce.service.impl;

import com.ept.ecommerce.dto.auth.LoginResponse;
import com.ept.ecommerce.entity.User;
import com.ept.ecommerce.exception.InvalidCredentialsException;
import com.ept.ecommerce.repository.UserRepository;
import com.ept.ecommerce.security.JwtService;
import com.ept.ecommerce.service.AuthService;
import com.ept.ecommerce.validation.FieldValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String GENERIC_MESSAGE = "Email ou mot de passe incorrect";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(String rawEmail, String password) {
        String normalizedEmail = FieldValidator.normalizeEmail(rawEmail);

        User user = userRepository.findByEmail(normalizedEmail)
                
                .orElseThrow(() -> new InvalidCredentialsException(GENERIC_MESSAGE));

        if (password == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException(GENERIC_MESSAGE);
        }

        String token = jwtService.generateToken(user.getId());
        return LoginResponse.bearer(token, jwtService.getTtlSeconds());
    }
}
