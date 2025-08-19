CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TYPE role AS ENUM ('ADMIN', 'EMPLOYEE');

CREATE TYPE expense_type AS ENUM ('MEALS', 'TRAVEL', 'STAY', 'OTHER');

CREATE TYPE expense_status AS ENUM ('PENDING', 'APPROVED', 'REJECTED');

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    employee_id VARCHAR(255) UNIQUE,
    role VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE expense (
    id SERIAL PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    expense_type VARCHAR(255) NOT NULL,
    receipt_path TEXT,
    description TEXT,
    amount DOUBLE PRECISION,
    date DATE,
    user_email VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMP
);

CREATE TABLE comments (
    id SERIAL PRIMARY KEY,
    text VARCHAR(1000) NOT NULL,
    expense_id INTEGER NOT NULL REFERENCES expense(id),
    user_id UUID NOT NULL REFERENCES users(id),
    user_role VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


