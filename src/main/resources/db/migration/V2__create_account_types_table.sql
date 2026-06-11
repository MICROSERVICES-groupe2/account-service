CREATE TABLE account_types (
    id UUID PRIMARY KEY,
    operator_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    plafond_depot DECIMAL(18, 2) NULL,
    plafond_retrait DECIMAL(18, 2) NULL,
    plafond_solde DECIMAL(18, 2) NULL,
    frais_gestion DECIMAL(18, 2) NOT NULL
);

CREATE UNIQUE INDEX idx_account_types_operator_type ON account_types(operator_id, type);
