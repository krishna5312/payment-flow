CREATE TABLE IF NOT EXISTS payment_entity
(
    id              UUID NOT NULL,
    amount          NUMERIC(19, 2),
    currency        CHAR(3),
    status          VARCHAR(255),
    idempotency_key VARCHAR(255),
    created_at      TIMESTAMPTZ,
    CONSTRAINT pk_paymententity PRIMARY KEY (id),
    CONSTRAINT unique_idempotency_key UNIQUE (idempotency_key)
);