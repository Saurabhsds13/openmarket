package com.openmarket.account.application;

import com.openmarket.account.domain.EmailAlreadyRegisteredException;
import com.openmarket.account.domain.Investor;
import com.openmarket.account.domain.InvestorNotFoundException;
import com.openmarket.account.infrastructure.InvestorRepository;
import com.openmarket.shared.domain.InvalidRequestException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases for investors. Investor data is fictional (ADR 0008). */
@Service
public class InvestorService {

    private final InvestorRepository repository;
    private final Clock clock;

    public InvestorService(InvestorRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public Investor register(String fullName, String email) {
        Investor investor;
        try {
            investor = Investor.register(fullName, email, Instant.now(clock));
        } catch (IllegalArgumentException e) {
            // Domain validation failed. Translate it, so only deliberate messages reach the client.
            throw new InvalidRequestException(e.getMessage());
        }

        // Friendly check first. The UNIQUE constraint below is the real guard when two requests race.
        if (repository.existsByEmail(investor.getEmail())) {
            throw new EmailAlreadyRegisteredException(investor.getEmail());
        }
        try {
            return repository.saveAndFlush(investor);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyRegisteredException(investor.getEmail());
        }
    }

    @Transactional(readOnly = true)
    public Investor getById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new InvestorNotFoundException(id));
    }
}
