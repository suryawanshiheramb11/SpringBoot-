package com.devconnect.DevConnect.exception;

/**
 * Thrown by the service layer when a create/update would violate a uniqueness rule
 * (e.g. developer email/phone already used). Mapped to 409 CONFLICT.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
