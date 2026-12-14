package com.devconnect.DevConnect.exception;

/**
 * Thrown by the service layer when a requested record (or a record referenced
 * by ID inside a request body) does not exist. Mapped to 404 NOT FOUND.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
