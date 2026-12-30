ALTER TABLE publish_payment_event
    ADD CONSTRAINT foreign_key_payment_uid FOREIGN KEY (payment_uid) REFERENCES payments;