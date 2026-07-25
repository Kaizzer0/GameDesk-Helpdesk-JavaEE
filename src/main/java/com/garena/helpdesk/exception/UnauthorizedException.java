package com.garena.helpdesk.exception;

public class UnauthorizedException extends AppException {
    public UnauthorizedException(String message) {
        super(message, 401, "UNAUTHORIZED");
    }
}
