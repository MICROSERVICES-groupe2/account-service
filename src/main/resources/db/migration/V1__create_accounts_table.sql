CREATE TABLE accounts (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    solde DECIMAL(18, 2) NOT NULL,
    devise VARCHAR(10) NOT NULL,
    statut VARCHAR(50) NOT NULL,
    date_creation TIMESTAMP NOT NULL,
    date_cloture TIMESTAMP NULL
);

CREATE INDEX idx_accounts_client_id ON accounts(client_id);
