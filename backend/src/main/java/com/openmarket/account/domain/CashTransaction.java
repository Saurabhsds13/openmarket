package com.openmarket.account.domain;

import com.openmarket.shared.domain.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

/**
 * One cash movement on a trading account. Append-only: a row is inserted once and never changed,
 * which is why the entity is {@code @Immutable} and has no version column.
 */
@Entity
@Immutable
@Table(name = "account_cash_transactions")
public class CashTransaction {

    @Id
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CashTransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Required by JPA. Not for application code. */
    protected CashTransaction() {
    }

    private CashTransaction(UUID accountId, CashTransactionType type, Money amount, Money balanceAfter,
                            String idempotencyKey, Instant now) {
        this.id = UUID.randomUUID();
        this.accountId = accountId;
        this.type = type;
        this.amount = amount.amount();
        this.balanceAfter = balanceAfter.amount();
        this.idempotencyKey = idempotencyKey;
        this.createdAt = now;
    }

    public static CashTransaction deposit(UUID accountId, Money amount, Money balanceAfter,
                                          String idempotencyKey, Instant now) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(balanceAfter, "balanceAfter must not be null");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey must not be null");
        Objects.requireNonNull(now, "now must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("A deposit amount must be positive but was " + amount);
        }
        return new CashTransaction(accountId, CashTransactionType.DEPOSIT, amount, balanceAfter,
                idempotencyKey, now);
    }

    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public CashTransactionType getType() {
        return type;
    }

    public Money getAmount() {
        return new Money(amount);
    }

    public Money getBalanceAfter() {
        return new Money(balanceAfter);
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof CashTransaction other && id != null && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
