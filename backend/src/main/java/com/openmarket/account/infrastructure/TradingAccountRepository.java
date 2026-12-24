package com.openmarket.account.infrastructure;

import com.openmarket.account.domain.TradingAccount;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradingAccountRepository extends JpaRepository<TradingAccount, UUID> {

    List<TradingAccount> findByInvestorId(UUID investorId);
}
