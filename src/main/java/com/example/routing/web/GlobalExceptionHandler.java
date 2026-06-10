package com.example.routing.web;

import com.example.routing.service.RouteNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * No land route (or an unknown country code) results in HTTP 400 as required.
     */
    @ExceptionHandler(RouteNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoRoute(RouteNotFoundException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
