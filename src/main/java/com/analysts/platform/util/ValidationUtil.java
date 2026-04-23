package com.analysts.platform.util;

import com.analysts.platform.exception.AppException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Set;
import java.util.stream.Collectors;

public class ValidationUtil {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    /**
     * Валидирует объект с помощью Jakarta Validation и выбрасывает исключение при нарушениях.
     *
     * @param <T>    тип валидируемого объекта
     * @param object объект для валидации; не должен быть {@code null}
     * @throws AppException с HTTP 400, если хотя бы одно ограничение нарушено
     */
    public static <T> void validate(T object) {
        Set<ConstraintViolation<T>> violations = VALIDATOR.validate(object);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw AppException.badRequest(message);
        }
    }
}
