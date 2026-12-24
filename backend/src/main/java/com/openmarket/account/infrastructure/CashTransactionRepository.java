package com.openmarket.account.infrastructure;

import com.openmarket.account.domain.CashTransaction;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CashTransactionRepository extends JpaRepository<CashTransaction, UUID> {

    /** Finds an earlier request with the same idempotency key, so a retry can return the original result. */
    Optional<CashTransaction> findByAccountIdAndIdempotencyKey(UUID accountId, String idempotencyKey);
}
