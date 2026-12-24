package com.openmarket.account.api;

import com.openmarket.account.domain.Investor;
import com.openmarket.account.domain.InvestorStatus;
import java.time.Instant;
import java.util.UUID;

public record InvestorResponse(UUID id, String fullName, String email, InvestorStatus status, Instant createdAt) {

    public static InvestorResponse from(Investor investor) {
        return new InvestorResponse(
                investor.getId(),
                investor.getFullName(),
                investor.getEmail(),
                investor.getStatus(),
                investor.getCreatedAt());
    }
}
