-- V5: trading accounts and their cash balance. Owned by the account module.
CREATE TABLE trading_accounts (
    id           BINARY(16)    NOT NULL,
    investor_id  BINARY(16)    NOT NULL,
    currency     CHAR(3)       NOT NULL,
    cash_balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    status       VARCHAR(20)   NOT NULL,
    created_at   DATETIME(6)   NOT NULL,
    updated_at   DATETIME(6)   NOT NULL,
    version      BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_trading_accounts_investor FOREIGN KEY (investor_id) REFERENCES investors (id),
    CONSTRAINT ck_trading_accounts_currency CHECK (currency = 'INR'),
    CONSTRAINT ck_trading_accounts_cash_balance CHECK (cash_balance >= 0),
    CONSTRAINT ck_trading_accounts_status CHECK (status IN ('ACTIVE', 'CLOSED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
