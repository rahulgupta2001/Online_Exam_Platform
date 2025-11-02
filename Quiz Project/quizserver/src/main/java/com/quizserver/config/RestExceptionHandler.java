package com.quizserver.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(HttpMessageConversionException.class)
    public ResponseEntity<String> handleJackson(HttpMessageConversionException ex) {
        return ResponseEntity.badRequest().body(ex.getMostSpecificCause().getMessage());
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<?> handleValidation(BindException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getAllErrors());
    }

    /* catch‑all */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleOther(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(500).body("Server error: " + ex.getMessage());
    }
}
