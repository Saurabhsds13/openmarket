-- V2: securities master. Owned by the instrument module.
CREATE TABLE instruments (
    id             BINARY(16)    NOT NULL,
    symbol         VARCHAR(20)   NOT NULL,
    name           VARCHAR(100)  NOT NULL,
    isin           CHAR(12)      NULL,
    tick_size      DECIMAL(9,4)  NOT NULL,
    lot_size       INT           NOT NULL DEFAULT 1,
    previous_close DECIMAL(19,4) NULL,
    status         VARCHAR(20)   NOT NULL,
    created_at     DATETIME(6)   NOT NULL,
    updated_at     DATETIME(6)   NOT NULL,
    version        BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_instruments_symbol UNIQUE (symbol),
    CONSTRAINT uq_instruments_isin UNIQUE (isin),
    CONSTRAINT ck_instruments_tick_size CHECK (tick_size > 0),
    CONSTRAINT ck_instruments_lot_size CHECK (lot_size > 0),
    CONSTRAINT ck_instruments_previous_close CHECK (previous_close IS NULL OR previous_close > 0),
    CONSTRAINT ck_instruments_status CHECK (status IN ('ACTIVE', 'HALTED', 'DELISTED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
