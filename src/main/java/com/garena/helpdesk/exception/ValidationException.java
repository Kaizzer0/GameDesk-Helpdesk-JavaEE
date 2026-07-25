package com.garena.helpdesk.exception;

public class ValidationException extends AppException {
    public ValidationException(String message) {
        super(message, 400, "VALIDATION_ERROR");
    }
}
