package com.garena.helpdesk.validator;

import com.garena.helpdesk.exception.ValidationException;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Kich hoat Bean Validation (jakarta.validation) tren cac DTO co annotation @NotBlank/@Email/@Size...
 * Servlet thuan (khong nhu JAX-RS) KHONG tu dong validate request body, nen phai goi tay
 * RequestValidator.validate(dto) o dau moi Servlet truoc khi dua DTO xuong tang Service.
 */
public final class RequestValidator {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    private RequestValidator() {}

    public static <T> void validate(T dto) {
        Set<ConstraintViolation<T>> violations = VALIDATOR.validate(dto);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            throw new ValidationException(message);
        }
    }
}
