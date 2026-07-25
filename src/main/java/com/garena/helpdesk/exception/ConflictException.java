package com.garena.helpdesk.exception;

/** Vi du: ticket dang bi khoa boi Staff khac , email da ton tai... */
public class ConflictException extends AppException {
    public ConflictException(String message) {
        super(message, 409, "CONFLICT");
    }
}
