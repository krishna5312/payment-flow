package com.paymentflow.payment.entity;

import com.paymentflow.payment.data.PublishStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Getter
@Table(name = "publish_payment_event")
public class PublishPaymentEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID paymentEventPublishUid;
    private UUID eventId;
    private UUID paymentUid;
    private int version;
    private Instant createdAt;
    @Setter
    private Instant publishedAt;

    public PublishPaymentEventEntity(UUID eventId, PublishStatus status, int version, UUID paymentUid, Instant createdAt) {
        this.eventId = eventId;
        this.status = status;
        this.version = version;
        this.paymentUid = paymentUid;
        this.createdAt = createdAt;
    }

    @Setter
    @Enumerated(EnumType.STRING)
    private PublishStatus status;

}
