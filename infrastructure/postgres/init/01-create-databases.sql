SELECT format('CREATE DATABASE %I OWNER %I', 'core_banking_db', current_user)
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'core_banking_db')
\gexec

SELECT format('CREATE DATABASE %I OWNER %I', 'credit_card_db', current_user)
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'credit_card_db')
\gexec

SELECT format('CREATE DATABASE %I OWNER %I', 'insurance_db', current_user)
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'insurance_db')
\gexec
