package com.paymentflow.payment.repository;

import com.paymentflow.payment.entity.PaymentCreatedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PaymentCreatedEventRepository extends JpaRepository<PaymentCreatedEventEntity, UUID> {
}
