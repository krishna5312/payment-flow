package com.paymentflow.payment.repository;

import com.paymentflow.payment.entity.PublishPaymentEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface PublishPaymentEventRepository extends JpaRepository<PublishPaymentEventEntity, UUID> {
    // List<PublishPaymentEventEntity> findAllByStatus(PublishStatus status, Pageable pageable);

    @Modifying
    @Query(value = """
            UPDATE publish_payment_event
            SET status = 'PROCESSING', published_at = NOW()
            WHERE payment_event_publish_uid IN (
                SELECT payment_event_publish_uid
                FROM publish_payment_event
                WHERE status = 'PENDING'
                ORDER BY created_at ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            RETURNING *
            """, nativeQuery = true)
    List<PublishPaymentEventEntity> getPublishableMessagesInBatch(@Param("batchSize") int batchSize);

    @Transactional
    @Modifying
    @Query(value = "UPDATE publish_payment_event SET status = 'PUBLISHED', published_at = NOW() WHERE payment_event_publish_uid IN (:ids)", nativeQuery = true)
    void markAsPublished(@Param("ids") List<UUID> ids);

    @Transactional
    @Modifying
    @Query(value = "UPDATE publish_payment_event SET status = 'PENDING', retry_count = retry_count + 1 WHERE payment_event_publish_uid = :id", nativeQuery = true)
    void markForRetry(@Param("id") UUID id);
}
