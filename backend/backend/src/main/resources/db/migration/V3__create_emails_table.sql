CREATE TABLE emails (
    id UUID PRIMARY KEY,

    user_id UUID NOT NULL
        REFERENCES users(id)
        ON DELETE CASCADE,

    sender_id UUID NOT NULL
        REFERENCES senders(id)
        ON DELETE RESTRICT,

    recipient VARCHAR(320) NOT NULL,
    subject VARCHAR(998) NOT NULL,
    body TEXT NOT NULL,

    scheduled_at TIMESTAMPTZ,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    attempts INTEGER NOT NULL DEFAULT 0,
    locked_at TIMESTAMPTZ,
    sent_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_emails_status
        CHECK (
            status IN (
                'DRAFT',
                'SCHEDULED',
                'CANCELLED',
                'SENDING',
                'SENT',
                'FAILED'
            )
        ),

    CONSTRAINT chk_emails_attempts
        CHECK (attempts >= 0),

    CONSTRAINT chk_emails_scheduled_at
        CHECK (
            status <> 'SCHEDULED'
            OR scheduled_at IS NOT NULL
        )
);

CREATE INDEX idx_emails_user_id
    ON emails(user_id);

CREATE INDEX idx_emails_sender_id
    ON emails(sender_id);

CREATE INDEX idx_emails_due
    ON emails(scheduled_at)
    WHERE status = 'SCHEDULED';
