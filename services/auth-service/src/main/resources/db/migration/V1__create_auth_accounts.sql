CREATE TABLE auth_accounts
(
    id UUID PRIMARY KEY,

    email VARCHAR(254) NOT NULL,

    username VARCHAR(20) NOT NULL,

    password_hash VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_auth_email
        UNIQUE (email),

    CONSTRAINT uk_auth_username
        UNIQUE (username)
);
