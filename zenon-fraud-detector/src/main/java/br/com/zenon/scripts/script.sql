CREATE TABLE transactions
(
    id                    BIGSERIAL        PRIMARY KEY,
    step                  INT              NOT NULL,
    type                  TEXT             NOT NULL,
    amount                NUMERIC(19, 6)   NOT NULL,
    name_origin           TEXT             NOT NULL,
    old_balance_origin    NUMERIC(19, 6)   NOT NULL,
    new_balance_origin    NUMERIC(19, 6)   NOT NULL,
    name_recipient        TEXT             NOT NULL,
    old_balance_recipient NUMERIC(19, 6)   NOT NULL,
    new_balance_recipient NUMERIC(19, 6)   NOT NULL,
    is_fraud              BOOLEAN          NOT NULL DEFAULT false,
    is_flagged_fraud      BOOLEAN          NOT NULL DEFAULT false
);

CREATE INDEX IF NOT EXISTS transactions_name_origin_idx ON transactions (name_origin);