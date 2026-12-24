package com.openmarket.account.domain;

import com.openmarket.shared.domain.ResourceNotFoundException;
import java.util.UUID;

public class AccountNotFoundException extends ResourceNotFoundException {

    public AccountNotFoundException(UUID id) {
        super("Trading account not found: " + id);
    }
}
