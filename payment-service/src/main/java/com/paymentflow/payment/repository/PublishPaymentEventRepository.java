package com.paymentflow.payment.repository;

import com.paymentflow.payment.data.PublishStatus;
import com.paymentflow.payment.entity.PublishPaymentEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PublishPaymentEventRepository extends JpaRepository<PublishPaymentEventEntity, UUID> {
    List<PublishPaymentEventEntity> findAllByStatus(PublishStatus status);
}
