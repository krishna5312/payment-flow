package com.paymentflow.payment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "payment_created_event")
public class PaymentCreatedEventEntity {
    @Id
    private UUID eventId;

    private String eventType;
    private Integer schemaVersion;
    private UUID paymentId;
    private BigDecimal amount;
    private String currency;
    private Instant createdAt;
}
