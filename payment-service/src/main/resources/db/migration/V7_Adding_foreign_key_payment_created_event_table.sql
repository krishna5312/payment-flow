ALTER TABLE payment_created_event
    ADD CONSTRAINT foreign_key_payment_id FOREIGN KEY (payment_id) REFERENCES payments;