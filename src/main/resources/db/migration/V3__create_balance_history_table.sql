CREATE TABLE balance_history (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    solde DECIMAL(18, 2) NOT NULL,
    date_snapshot DATE NOT NULL
);

CREATE UNIQUE INDEX idx_balance_history_account_date ON balance_history(account_id, date_snapshot);
