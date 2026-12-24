-- V6: append-only history of cash movements. Rows are inserted and never updated or deleted.
-- balance_after lets the history always explain the account balance.
-- The unique key (account_id, idempotency_key) stops a retried request from crediting twice.
CREATE TABLE account_cash_transactions (
    id              BINARY(16)    NOT NULL,
    account_id      BINARY(16)    NOT NULL,
    type            VARCHAR(20)   NOT NULL,
    amount          DECIMAL(19,2) NOT NULL,
    balance_after   DECIMAL(19,2) NOT NULL,
    idempotency_key VARCHAR(64)   NOT NULL,
    created_at      DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_cash_transactions_account FOREIGN KEY (account_id) REFERENCES trading_accounts (id),
    CONSTRAINT uq_cash_transactions_idempotency UNIQUE (account_id, idempotency_key),
    CONSTRAINT ck_cash_transactions_type CHECK (type IN ('DEPOSIT')),
    CONSTRAINT ck_cash_transactions_amount CHECK (amount > 0),
    CONSTRAINT ck_cash_transactions_balance_after CHECK (balance_after >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
