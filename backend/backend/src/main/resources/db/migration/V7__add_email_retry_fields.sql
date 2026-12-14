ALTER TABLE emails
ADD COLUMN next_attempt_at TIMESTAMPTZ,
ADD COLUMN last_error TEXT,
ADD COLUMN failed_at TIMESTAMPTZ;

CREATE INDEX idx_emails_retry_due
ON emails (next_attempt_at)
WHERE status = 'SCHEDULED';

CREATE INDEX idx_emails_stuck_sending
ON emails (locked_at)
WHERE status = 'SENDING';