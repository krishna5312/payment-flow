CREATE INDEX idx_publish_payment_event_status
    ON publish_payment_event (status);
CREATE INDEX idx_publish_payment_event_pending
    ON publish_payment_event (payment_event_publish_uid)
    WHERE status = 'PENDING';