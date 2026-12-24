package com.openmarket.account.application;

import com.openmarket.account.domain.AccountNotFoundException;
import com.openmarket.account.domain.Investor;
import com.openmarket.account.domain.InvestorNotActiveException;
import com.openmarket.account.domain.InvestorNotFoundException;
import com.openmarket.account.domain.TradingAccount;
import com.openmarket.account.infrastructure.InvestorRepository;
import com.openmarket.account.infrastructure.TradingAccountRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases for trading accounts. Deposits are added in the next step. */
@Service
public class AccountService {

    private final TradingAccountRepository accountRepository;
    private final InvestorRepository investorRepository;
    private final Clock clock;

    public AccountService(TradingAccountRepository accountRepository, InvestorRepository investorRepository,
                          Clock clock) {
        this.accountRepository = accountRepository;
        this.investorRepository = investorRepository;
        this.clock = clock;
    }

    /** Opens a zero-balance account. An investor may hold several accounts. */
    @Transactional
    public TradingAccount openAccount(UUID investorId) {
        Investor investor = investorRepository.findById(investorId)
                .orElseThrow(() -> new InvestorNotFoundException(investorId));
        if (!investor.isActive()) {
            throw new InvestorNotActiveException(investorId, investor.getStatus());
        }
        return accountRepository.save(TradingAccount.open(investorId, Instant.now(clock)));
    }

    @Transactional(readOnly = true)
    public TradingAccount getById(UUID id) {
        return accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
    }
}
