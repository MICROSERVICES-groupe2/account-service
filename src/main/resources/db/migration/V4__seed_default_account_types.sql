-- Seed des configurations de plafonds pour l'opérateur par défaut (00000000-...).
-- Sans ces lignes, la création de compte échoue (findByOperatorIdAndType -> not found).
-- L'operatorId 00000000-0000-0000-0000-000000000000 est l'identifiant de config "opérateur par défaut"
-- attendu par account-service lors de la création d'un compte.
INSERT INTO account_types (id, operator_id, type, plafond_depot, plafond_retrait, plafond_solde, frais_gestion)
VALUES
 ('00000000-0000-0000-0000-0000000000c1', '00000000-0000-0000-0000-000000000000', 'COURANT',      10000000, 5000000, 10000000, 0),
 ('00000000-0000-0000-0000-0000000000e2', '00000000-0000-0000-0000-000000000000', 'EPARGNE',        5000000, 2000000, 50000000, 0),
 ('00000000-0000-0000-0000-0000000000d3', '00000000-0000-0000-0000-000000000000', 'MOBILE_MONEY',   2000000, 1000000, 10000000, 0)
ON CONFLICT (operator_id, type) DO NOTHING;
