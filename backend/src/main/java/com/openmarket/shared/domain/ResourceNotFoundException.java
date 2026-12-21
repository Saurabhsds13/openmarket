package com.openmarket.shared.domain;

/** Base class for "the thing you asked for does not exist". The API layer maps it to HTTP 404. */
public abstract class ResourceNotFoundException extends RuntimeException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}
