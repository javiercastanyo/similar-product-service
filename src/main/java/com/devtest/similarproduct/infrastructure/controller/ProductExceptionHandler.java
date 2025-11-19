package com.devtest.similarproduct.infrastructure.controller;

import com.devtest.similarproduct.domain.exception.SimilarProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ProductExceptionHandler {

    @ExceptionHandler(SimilarProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleSimilarProductNotFound(SimilarProductNotFoundException ex) {
        return Map.of("error", ex.getMessage());
    }
}
