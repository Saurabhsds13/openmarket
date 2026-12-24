package com.openmarket.shared.domain;

/** Base class for "this already exists". The API layer maps it to HTTP 409. */
public abstract class DuplicateResourceException extends RuntimeException {

    protected DuplicateResourceException(String message) {
        super(message);
    }
}
