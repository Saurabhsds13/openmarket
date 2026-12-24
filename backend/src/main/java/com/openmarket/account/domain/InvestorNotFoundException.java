package com.openmarket.account.domain;

import com.openmarket.shared.domain.ResourceNotFoundException;
import java.util.UUID;

public class InvestorNotFoundException extends ResourceNotFoundException {

    public InvestorNotFoundException(UUID id) {
        super("Investor not found: " + id);
    }
}
