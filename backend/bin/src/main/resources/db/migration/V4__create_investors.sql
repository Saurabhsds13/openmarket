-- V4: investors (fictional data only, see ADR 0008). Owned by the account module.
-- No PAN, Aadhaar, phone, address or bank details are stored.
CREATE TABLE investors (
    id         BINARY(16)   NOT NULL,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(254) NOT NULL,
    status     VARCHAR(20)  NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    version    BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_investors_email UNIQUE (email),
    CONSTRAINT ck_investors_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
