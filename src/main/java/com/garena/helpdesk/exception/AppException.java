package com.garena.helpdesk.exception;

import jakarta.ejb.ApplicationException;

/** Exception goc cho toan bo tang Service - mang theo ma HTTP status de Servlet tra loi dung chuan. */
@ApplicationException(rollback = true)
public class AppException extends RuntimeException {
    private final int httpStatus;
    private final String errorCode;

    public AppException(String message, int httpStatus, String errorCode) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public int getHttpStatus() { return httpStatus; }
    public String getErrorCode() { return errorCode; }
}
