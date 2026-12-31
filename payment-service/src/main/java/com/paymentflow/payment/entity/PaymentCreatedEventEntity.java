package com.paymentflow.payment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "payment_created_event")
public class PaymentCreatedEventEntity {
    @Id
    private UUID eventId;

    private String eventType;
    private Integer schemaVersion;
    private UUID paymentId;
    private BigDecimal amount;

    public PaymentCreatedEventEntity(String eventType, Integer schemaVersion, UUID paymentId, BigDecimal amount, String currency, Instant createdAt) {
        this.eventType = eventType;
        this.schemaVersion = schemaVersion;
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.createdAt = createdAt;
    }

    private String currency;
    private Instant createdAt;
}
