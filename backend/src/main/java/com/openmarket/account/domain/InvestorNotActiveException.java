package com.openmarket.account.domain;

import com.openmarket.shared.domain.BusinessRuleViolationException;
import java.util.UUID;

public class InvestorNotActiveException extends BusinessRuleViolationException {

    public InvestorNotActiveException(UUID investorId, InvestorStatus status) {
        super("Investor " + investorId + " is " + status + " and cannot open an account");
    }
}
