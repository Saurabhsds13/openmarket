package com.openmarket.account.domain;

import com.openmarket.shared.domain.DuplicateResourceException;

public class EmailAlreadyRegisteredException extends DuplicateResourceException {

    public EmailAlreadyRegisteredException(String email) {
        super("An investor with this email is already registered: " + email);
    }
}
