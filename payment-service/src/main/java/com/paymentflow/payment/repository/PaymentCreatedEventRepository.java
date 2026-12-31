package com.paymentflow.payment.repository;

import com.paymentflow.payment.entity.PaymentCreatedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Repository
public interface PaymentCreatedEventRepository extends JpaRepository<PaymentCreatedEventEntity, UUID> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO payment_created_event (event_id, payment_id, amount, created_at)
            VALUES (:eventId, :paymentId, :amount, :createdAt)
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int insertIgnoreDuplicate(
            @Param("eventId") UUID eventId,
            @Param("paymentId") UUID paymentId,
            @Param("amount") BigDecimal amount,
            @Param("createdAt") Instant createdAt
    );
}

