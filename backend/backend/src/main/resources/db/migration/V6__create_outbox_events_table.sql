CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,

    email_id UUID NOT NULL
        REFERENCES emails(id)
        ON DELETE CASCADE,

    event_type VARCHAR(50) NOT NULL,

    scheduled_at TIMESTAMPTZ NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    attempts INTEGER NOT NULL DEFAULT 0,

    locked_at TIMESTAMPTZ,

    published_at TIMESTAMPTZ,

    last_error TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_outbox_status
        CHECK (status IN ('PENDING', 'PROCESSING', 'PUBLISHED')),

    CONSTRAINT chk_outbox_attempts
        CHECK (attempts >= 0),

    CONSTRAINT uq_outbox_email_event
        UNIQUE (email_id, event_type)
);

CREATE INDEX idx_outbox_status_created
    ON outbox_events(status, created_at);

CREATE INDEX idx_outbox_locked_at
    ON outbox_events(locked_at);