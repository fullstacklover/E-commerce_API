package com.ept.ecommerce.validation;

import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.exception.FieldValidationException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;







public final class FieldValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private FieldValidator() {
    }

    public static Map<String, String> newErrorBag() {
        return new LinkedHashMap<>();
    }

    public static void failIfErrors(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }
    }

    
    public static String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }

    
    public static String normalizeEmail(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    




    public static String validateName(String field, String rawValue, Map<String, String> errors) {
        String trimmed = trimOrNull(rawValue);
        if (trimmed == null || trimmed.isEmpty()) {
            errors.put(field, "Le champ est obligatoire");
            return null;
        }
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            errors.put(field, "La longueur doit etre comprise entre 2 et 100 caracteres");
            return null;
        }
        return trimmed;
    }

    



    public static String validateEmail(String rawValue, Map<String, String> errors) {
        String normalized = normalizeEmail(rawValue);
        if (normalized == null || normalized.isEmpty()) {
            errors.put("email", "Le champ est obligatoire");
            return null;
        }
        if (normalized.length() > 254) {
            errors.put("email", "254 caracteres au maximum");
            return null;
        }
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            errors.put("email", "Le format de l'email est invalide");
            return null;
        }
        return normalized;
    }

    



    public static String validatePasswordRequired(String rawValue, Map<String, String> errors) {
        if (rawValue == null || rawValue.isEmpty()) {
            errors.put("password", "Le mot de passe est obligatoire");
            return null;
        }
        return validatePasswordLength(rawValue, errors) ? rawValue : null;
    }

    




    public static String validatePasswordOptional(String rawValue, Map<String, String> errors) {
        if (rawValue == null) {
            return null;
        }
        if (rawValue.isEmpty()) {
            errors.put("password", "Le mot de passe ne doit pas etre vide s'il est fourni");
            return null;
        }
        return validatePasswordLength(rawValue, errors) ? rawValue : null;
    }

    private static boolean validatePasswordLength(String rawValue, Map<String, String> errors) {
        
        
        
        int length = rawValue.codePointCount(0, rawValue.length());
        boolean ok = true;
        if (length < 8) {
            errors.put("password", "8 caracteres minimum");
            ok = false;
        } else if (length > 72) {
            errors.put("password", "72 caracteres maximum");
            ok = false;
        }
        return ok;
    }

    
    public static Role validateRole(String rawValue, Map<String, String> errors) {
        if (rawValue == null || rawValue.isBlank()) {
            errors.put("role", "Le role est obligatoire");
            return null;
        }
        try {
            return Role.valueOf(rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            errors.put("role", "Valeur hors enumeration (USER ou ADMIN attendu)");
            return null;
        }
    }

    
    public static String validateDescription(String rawValue, Map<String, String> errors) {
        if (rawValue == null) {
            return null;
        }
        if (rawValue.length() > 1000) {
            errors.put("description", "1000 caracteres au maximum");
        }
        return rawValue;
    }

    



    public static BigDecimal validatePrice(BigDecimal rawValue, Map<String, String> errors) {
        if (rawValue == null) {
            errors.put("price", "Le prix est obligatoire");
            return null;
        }
        if (rawValue.signum() <= 0) {
            errors.put("price", "Le prix doit etre strictement positif");
            return null;
        }
        if (rawValue.scale() > 2) {
            errors.put("price", "Au plus deux chiffres apres la virgule");
            return null;
        }
        return rawValue;
    }
}
