CREATE INDEX idx_emails_status_scheduled_at
ON emails(status, scheduled_at)
WHERE status = 'SCHEDULED';