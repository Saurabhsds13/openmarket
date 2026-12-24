package com.openmarket.account.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * A fictional investor. Only a name and an email are stored, never real KYC data (ADR 0008).
 */
@Entity
@Table(name = "investors")
public class Investor {

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    @Id
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 254)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvestorStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    /** Required by JPA. Not for application code. */
    protected Investor() {
    }

    private Investor(String fullName, String email, Instant now) {
        this.id = UUID.randomUUID();
        this.fullName = fullName;
        this.email = email;
        this.status = InvestorStatus.ACTIVE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Registers an investor. The email is trimmed and stored in lower case. */
    public static Investor register(String fullName, String email, Instant now) {
        Objects.requireNonNull(fullName, "fullName must not be null");
        Objects.requireNonNull(email, "email must not be null");
        Objects.requireNonNull(now, "now must not be null");

        String trimmedName = fullName.trim();
        if (trimmedName.isEmpty() || trimmedName.length() > 100) {
            throw new IllegalArgumentException("Full name must be 1 to 100 characters");
        }
        String normalisedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (normalisedEmail.length() > 254 || !EMAIL.matcher(normalisedEmail).matches()) {
            throw new IllegalArgumentException("Email is not valid: '" + email + "'");
        }
        return new Investor(trimmedName, normalisedEmail, now);
    }

    public boolean isActive() {
        return status == InvestorStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public InvestorStatus getStatus() {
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
        return this == o || (o instanceof Investor other && id != null && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
