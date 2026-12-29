ALTER TABLE publish_payment_event
    DROP CONSTRAINT foreign_event_id;

ALTER TABLE publish_payment_event
    ADD CONSTRAINT foreign_payment_event_id FOREIGN KEY (payment_uid) REFERENCES payments;
