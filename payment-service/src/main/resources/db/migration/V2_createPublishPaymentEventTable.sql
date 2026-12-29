CREATE TABLE IF NOT EXISTS publish_payment_event
(
    payment_event_publish_uid UUID    NOT NULL,
    event_id                  UUID,
    payment_uid               UUID,
    version                   INTEGER NOT NULL,
    status                    VARCHAR(20),
    CONSTRAINT pk_publish_payment_event PRIMARY KEY (payment_event_publish_uid),
    CONSTRAINT foreign_event_id FOREIGN KEY (payment_uid) REFERENCES payments,
    CONSTRAINT unique_event_id UNIQUE (event_id)
);