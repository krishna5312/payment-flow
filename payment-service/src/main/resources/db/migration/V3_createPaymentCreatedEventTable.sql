CREATE TABLE IF NOT EXISTS payment_created_event
(
    event_id       UUID NOT NULL,
    event_type     VARCHAR(255),
    schema_version INTEGER,
    payment_id     UUID,
    amount         DECIMAL,
    currency       VARCHAR(255),
    created_at     TIMESTAMP(6) WITH TIME ZONE,
    CONSTRAINT pk_paymentcreatedevent PRIMARY KEY (event_id)
);