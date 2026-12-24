package com.openmarket.shared.domain;

/**
 * The request is well formed but a business rule forbids it (for example, a suspended investor opening an
 * account). The API layer maps it to HTTP 422. Retrying the same request will not help.
 */
public abstract class BusinessRuleViolationException extends RuntimeException {

    protected BusinessRuleViolationException(String message) {
        super(message);
    }
}
