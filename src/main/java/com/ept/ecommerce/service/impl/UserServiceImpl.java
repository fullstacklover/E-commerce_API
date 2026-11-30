package com.ept.ecommerce.service.impl;

import com.ept.ecommerce.dto.user.UserResponse;
import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.entity.User;
import com.ept.ecommerce.exception.EmailAlreadyExistsException;
import com.ept.ecommerce.exception.FieldValidationException;
import com.ept.ecommerce.exception.ResourceNotFoundException;
import com.ept.ecommerce.repository.UserRepository;
import com.ept.ecommerce.service.UserService;
import com.ept.ecommerce.validation.FieldValidator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private static final Set<String> REGISTER_ALLOWED_KEYS = Set.of("name", "email", "password");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse register(Map<String, Object> rawBody) {
        
        if (rawBody.containsKey("role")) {
            throw new FieldValidationException(Map.of("role",
                    "Le role ne peut pas etre choisi a l'inscription publique"));
        }
        for (String key : rawBody.keySet()) {
            if (!REGISTER_ALLOWED_KEYS.contains(key)) {
                throw new FieldValidationException(Map.of(key, "Champ non attendu"));
            }
        }

        Object name = rawBody.get("name");
        Object email = rawBody.get("email");
        Object password = rawBody.get("password");

        return createInternal(
                name == null ? null : String.valueOf(name),
                email == null ? null : String.valueOf(email),
                password == null ? null : String.valueOf(password),
                Role.USER);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return UserResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional
    public UserResponse create(String name, String email, String password, String role) {
        Map<String, String> errors = FieldValidator.newErrorBag();
        Role parsedRole = FieldValidator.validateRole(role, errors);
        FieldValidator.failIfErrors(errors);
        return createInternal(name, email, password, parsedRole);
    }

    private UserResponse createInternal(String rawName, String rawEmail, String rawPassword, Role role) {
        Map<String, String> errors = FieldValidator.newErrorBag();
        String name = FieldValidator.validateName("name", rawName, errors);
        String email = FieldValidator.validateEmail(rawEmail, errors);
        String password = FieldValidator.validatePasswordRequired(rawPassword, errors);
        FieldValidator.failIfErrors(errors);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Cet email est deja utilise");
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .build();

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw translateUniqueEmailViolation(ex);
        }
        return UserResponse.from(user);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, String rawName, String rawEmail, String rawRole, String rawPassword) {
        return update(id, rawName, rawEmail, rawRole, rawPassword, rawPassword != null);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, String rawName, String rawEmail, String rawRole,
                               String rawPassword, boolean passwordProvided) {
        User user = findOrThrow(id);

        Map<String, String> errors = FieldValidator.newErrorBag();
        String name = FieldValidator.validateName("name", rawName, errors);
        String email = FieldValidator.validateEmail(rawEmail, errors);
        Role role = FieldValidator.validateRole(rawRole, errors);
        if (passwordProvided && rawPassword == null) {
            errors.put("password", "Le mot de passe ne peut pas etre null lorsqu'il est fourni");
        }
        String password = passwordProvided
                ? FieldValidator.validatePasswordRequired(rawPassword, errors)
                : null;
        FieldValidator.failIfErrors(errors);

        
        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Cet email est deja utilise par un autre compte");
        }

        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        if (password != null) {
            user.setPasswordHash(passwordEncoder.encode(password));
        } 

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw translateUniqueEmailViolation(ex);
        }
        return UserResponse.from(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = findOrThrow(id);
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsAdmin() {
        return userRepository.existsByRole(Role.ADMIN);
    }

    @Override
    @Transactional
    public UserResponse createAdminAccount(String name, String email, String password, Role role) {
        return createInternal(name, email, password, role);
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : id=" + id));
    }

    private EmailAlreadyExistsException translateUniqueEmailViolation(DataIntegrityViolationException ex) {
        String message = String.valueOf(ex.getMostSpecificCause().getMessage());
        if (message.toLowerCase().contains("uk_users_email")) {
            return new EmailAlreadyExistsException("Cet email est deja utilise");
        }
        
        
        throw ex;
    }
}
