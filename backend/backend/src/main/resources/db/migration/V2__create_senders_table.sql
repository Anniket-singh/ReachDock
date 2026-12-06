CREATE TABLE senders (
    id UUID PRIMARY KEY,

    user_id UUID NOT NULL
        REFERENCES users(id)
        ON DELETE CASCADE,

    display_name VARCHAR(100) NOT NULL,
    email VARCHAR(320) NOT NULL,

    smtp_host VARCHAR(255) NOT NULL,
    smtp_port INTEGER NOT NULL,

    smtp_username VARCHAR(320) NOT NULL,
    encrypted_smtp_password TEXT NOT NULL,

    smtp_starttls_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    smtp_ssl_enabled BOOLEAN NOT NULL DEFAULT FALSE,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_senders_smtp_port
        CHECK (smtp_port BETWEEN 1 AND 65535),

    CONSTRAINT chk_senders_security_mode
        CHECK (NOT (smtp_starttls_enabled AND smtp_ssl_enabled)),

    CONSTRAINT chk_senders_status
        CHECK (status IN ('PENDING', 'ACTIVE', 'ERROR'))
);

CREATE UNIQUE INDEX uq_senders_user_email
    ON senders (user_id, LOWER(email));

CREATE INDEX idx_senders_user_id
    ON senders (user_id);
