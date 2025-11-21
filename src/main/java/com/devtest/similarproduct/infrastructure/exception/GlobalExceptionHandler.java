package com.devtest.similarproduct.infrastructure.exception;

import com.devtest.similarproduct.application.exception.ProductRequestValidationException;
import com.devtest.similarproduct.domain.exception.ProductServiceInternalErrorException;
import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SimilarProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleSimilarProductNotFound(SimilarProductNotFoundException ex) {
        return Map.of("Product Not found", ex.getMessage());
    }
    @ExceptionHandler(ProductRequestValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleSimilarProductNotFound(ProductRequestValidationException ex) {
        return Map.of("Product Request", ex.getMessage());
    }

    @ExceptionHandler(ProductServiceInternalErrorException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleProductServiceUnavailability(ProductServiceInternalErrorException ex) {
        return Map.of(
                "error", "Internal Server Error",
                "message", ex.getMessage()
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> details = ex.getConstraintViolations().stream()
                .map(v -> Map.of(
                        "field", v.getPropertyPath().toString(),
                        "message", v.getMessage()
                ))
                .toList();

        return Map.of(
                "error", "Bad Request",
                "details", details
        );
    }
}
