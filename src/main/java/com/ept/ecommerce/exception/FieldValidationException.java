package com.ept.ecommerce.exception;

import java.util.Map;






public class FieldValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public FieldValidationException(Map<String, String> errors) {
        super("Donnees invalides");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
