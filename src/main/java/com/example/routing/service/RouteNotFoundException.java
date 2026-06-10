package com.example.routing.service;

/**
 * Thrown when no land route exists between two countries, or when an
 * origin/destination code is not a valid country. Mapped to HTTP 400.
 */
public class RouteNotFoundException extends RuntimeException {

    public RouteNotFoundException(String message) {
        super(message);
    }
}
