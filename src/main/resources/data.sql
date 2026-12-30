INSERT INTO accounts (holder_name, balance, daily_transfer_limit, created_at) VALUES ('Ana Ribeiro', 1500.00, 5000.00, CURRENT_TIMESTAMP);
INSERT INTO accounts (holder_name, balance, daily_transfer_limit, created_at) VALUES ('Bruno Teixeira', 800.00, 5000.00, CURRENT_TIMESTAMP);
INSERT INTO accounts (holder_name, balance, daily_transfer_limit, created_at) VALUES ('Carla Nunes', 12000.00, 3000.00, CURRENT_TIMESTAMP);

INSERT INTO statement_entries (account_id, type, amount, balance_after, created_at) VALUES (1, 'DEPOSIT', 1500.00, 1500.00, CURRENT_TIMESTAMP);
INSERT INTO statement_entries (account_id, type, amount, balance_after, created_at) VALUES (2, 'DEPOSIT', 800.00, 800.00, CURRENT_TIMESTAMP);
INSERT INTO statement_entries (account_id, type, amount, balance_after, created_at) VALUES (3, 'DEPOSIT', 12000.00, 12000.00, CURRENT_TIMESTAMP);
