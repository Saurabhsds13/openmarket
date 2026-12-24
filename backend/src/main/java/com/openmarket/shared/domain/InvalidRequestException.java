package com.openmarket.shared.domain;

/** The caller sent something that breaks a validation rule. The API layer maps it to HTTP 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
