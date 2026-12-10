package com.travel.catalog.service;

/**
 * Thrown when a requested resource does not exist. The web layer translates it
 * into an HTTP 404 response.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
