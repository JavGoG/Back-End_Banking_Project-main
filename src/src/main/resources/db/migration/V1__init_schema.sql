-- V1__init_schema.sql
-- Esquema inicial para PostgreSQL derivado de Customer y Account

CREATE TABLE IF NOT EXISTS customers (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    address    VARCHAR(255),
    user_name  VARCHAR(80)  NOT NULL,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    role       VARCHAR(30)  NOT NULL DEFAULT 'CUSTOMER',

    CONSTRAINT uq_customers_user_name UNIQUE (user_name),
    CONSTRAINT uq_customers_email     UNIQUE (email),
    CONSTRAINT chk_customers_role      CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS accounts (
    id          BIGSERIAL   PRIMARY KEY,
    number      BIGINT      NOT NULL,
    type        VARCHAR(30) NOT NULL,
    customer_id BIGINT      NOT NULL,

    CONSTRAINT uq_accounts_number   UNIQUE (number),
    CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT chk_accounts_type    CHECK (type IN ('SAVINGS', 'MARKET', 'BROKERAGE'))
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer_id ON accounts (customer_id);ions_target_account ON transactions(target_account_id);transactions_target_account ON transactions(target_account_id);ON accounts (customer_id);