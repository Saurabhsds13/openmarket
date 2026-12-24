package com.openmarket.account.domain;

import com.openmarket.shared.domain.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * The broker's record of one investor's cash. Cash is INR only in the first version.
 *
 * <p>The investor is referenced by id, not by an object link. That keeps this aggregate small and
 * avoids loading an investor every time an account is read.
 */
@Entity
@Table(name = "trading_accounts")
public class TradingAccount {

    public static final String CURRENCY = "INR";

    @Id
    private UUID id;

    @Column(name = "investor_id", nullable = false)
    private UUID investorId;

    @Column(nullable = false, length = 3, columnDefinition = "char(3)")
    private String currency;

    @Column(name = "cash_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal cashBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    /** Required by JPA. Not for application code. */
    protected TradingAccount() {
    }

    private TradingAccount(UUID investorId, Instant now) {
        this.id = UUID.randomUUID();
        this.investorId = investorId;
        this.currency = CURRENCY;
        this.cashBalance = Money.ZERO.amount();
        this.status = AccountStatus.ACTIVE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Opens an account with a zero balance. The caller checks that the investor may open accounts. */
    public static TradingAccount open(UUID investorId, Instant now) {
        Objects.requireNonNull(investorId, "investorId must not be null");
        Objects.requireNonNull(now, "now must not be null");
        return new TradingAccount(investorId, now);
    }

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public UUID getInvestorId() {
        return investorId;
    }

    public String getCurrency() {
        return currency;
    }

    public Money getCashBalance() {
        return new Money(cashBalance);
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof TradingAccount other && id != null && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
