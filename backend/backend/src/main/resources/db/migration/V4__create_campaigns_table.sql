
CREATE TABLE campaigns (
    id UUID PRIMARY KEY,

    user_id UUID NOT NULL
        REFERENCES users(id)
        ON DELETE CASCADE,

    sender_id UUID NOT NULL
        REFERENCES senders(id)
        ON DELETE RESTRICT,

    name VARCHAR(255) NOT NULL,

    subject VARCHAR(998) NOT NULL,

    body TEXT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    scheduled_at TIMESTAMPTZ,

    recipient_count INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_campaign_status
        CHECK (status IN ('DRAFT', 'SCHEDULED', 'CANCELLED')),

    CONSTRAINT chk_campaign_recipient_count
        CHECK (recipient_count >= 0),

    CONSTRAINT chk_campaign_schedule
        CHECK (status <> 'SCHEDULED' OR scheduled_at IS NOT NULL)
);

CREATE INDEX idx_campaigns_user_id
    ON campaigns(user_id);

CREATE INDEX idx_campaigns_sender_id
    ON campaigns(sender_id);

ALTER TABLE emails
ADD COLUMN campaign_id UUID
REFERENCES campaigns(id)
ON DELETE RESTRICT;

CREATE INDEX idx_emails_campaign_id
    ON emails(campaign_id);
