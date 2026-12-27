-- V1__init_schema.sql
-- Migración inicial ejecutada por Flyway para crear el esquema base en PostgreSQL.
-- El prefijo "V1__" indica versión 1 (se aplica una sola vez y queda registrada en flyway_schema_history).

-- Tabla de clientes / usuarios del banco
CREATE TABLE customers (
    -- Clave primaria autoincremental de 64 bits (equivale a Long con IDENTITY en JPA)
    id BIGSERIAL PRIMARY KEY,

    -- Nombre completo obligatorio (alineado con length = 120 en Customer)
    name VARCHAR(120) NOT NULL,

    -- Dirección postal opcional
    address VARCHAR(255),

    -- Nombre de usuario único para login; en snake_case para evitar problemas de mayúsculas/minúsculas en PostgreSQL
    user_name VARCHAR(80) NOT NULL UNIQUE,

    -- Contraseña (pensada para guardar un hash tipo BCrypt, no texto plano)
    password VARCHAR(255) NOT NULL,

    -- Correo electrónico único
    email VARCHAR(150) NOT NULL UNIQUE,

    -- Rol de autorización para Spring Security; por defecto 'CUSTOMER' si no se indica
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER',

    -- Restricción a nivel de BD: solo permite los roles esperados por el dominio
    CONSTRAINT chk_customers_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

-- Tabla de cuentas bancarias asociadas a un cliente
CREATE TABLE accounts (
    -- Clave primaria autoincremental
    id BIGSERIAL PRIMARY KEY,

    -- Número de cuenta único
    number BIGINT NOT NULL UNIQUE,

    -- Tipo de cuenta guardado como texto (coincide con @Enumerated(EnumType.STRING))
    type VARCHAR(30) NOT NULL,

    -- Clave foránea hacia customers.id (relación N:1, una cuenta pertenece a un cliente)
    customer_id BIGINT NOT NULL,

    -- Si se borra un cliente, se eliminan en cascada sus cuentas asociadas
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers (id)
        ON DELETE CASCADE,

    -- Restricción a nivel de BD: limita los valores al enum TypeAccount
    CONSTRAINT chk_accounts_type CHECK (type IN ('SAVINGS', 'MARKET', 'BROKERAGE'))
);

-- Índice para acelerar consultas tipo "buscar todas las cuentas de un cliente" (findAllByCustomerId)
CREATE INDEX idx_accounts_customer_id ON accounts (customer_id);