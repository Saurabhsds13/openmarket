package com.openmarket.account.api;

import com.openmarket.account.domain.AccountStatus;
import com.openmarket.account.domain.TradingAccount;
import java.time.Instant;
import java.util.UUID;

/** The cash balance is a string, never a JSON number (ADR 0004). */
public record AccountResponse(
        UUID id,
        UUID investorId,
        String currency,
        String cashBalance,
        AccountStatus status,
        Instant createdAt) {

    public static AccountResponse from(TradingAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getInvestorId(),
                account.getCurrency(),
                account.getCashBalance().toString(),
                account.getStatus(),
                account.getCreatedAt());
    }
}
