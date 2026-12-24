-- V3: fictional sample instruments so the simulator has something to trade.
-- ISINs start with 'ZZ', which is not a valid country code, so they cannot clash with real securities.
INSERT INTO instruments
    (id, symbol, name, isin, tick_size, lot_size, previous_close, status, created_at, updated_at, version)
VALUES
    (UUID_TO_BIN(UUID()), 'DEMOTECH',     'Demo Technologies Ltd', 'ZZDEMO000012', 0.0500, 1, 248.0000, 'ACTIVE',   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), 0),
    (UUID_TO_BIN(UUID()), 'SAMPLEBANK',   'Sample Bank Ltd',       'ZZSAMP000013', 0.0500, 1, 1520.5000, 'ACTIVE',  UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), 0),
    (UUID_TO_BIN(UUID()), 'FICTIONPOWER', 'Fiction Power Ltd',     'ZZFICT000014', 0.0100, 1, 42.3500, 'ACTIVE',    UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), 0),
    (UUID_TO_BIN(UUID()), 'TESTPHARMA',   'Test Pharma Ltd',       'ZZTEST000015', 0.0500, 1, 890.0000, 'HALTED',   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), 0),
    (UUID_TO_BIN(UUID()), 'OLDCO',        'Old Company Ltd',       'ZZOLDC000016', 0.0500, 1, 12.0500, 'DELISTED',  UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), 0);
