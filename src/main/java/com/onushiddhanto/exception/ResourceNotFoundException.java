package com.onushiddhanto.exception;

/**
 * Thrown when a requested entity cannot be found. Maps to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Object identifier) {
        super("%s পাওয়া যায়নি: %s".formatted(resource, identifier));
    }
}
