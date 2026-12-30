ALTER TABLE publish_payment_event
    ADD COLUMN created_at timestamptz;
ALTER TABLE publish_payment_event
    ADD COLUMN published_at timestamptz;

CREATE INDEX CONCURRENTLY idx_outbox_pending_created
    ON publish_payment_event (created_at ASC)
    WHERE status = 'PENDING';

DROP INDEX IF EXISTS idx_publish_payment_event_status;