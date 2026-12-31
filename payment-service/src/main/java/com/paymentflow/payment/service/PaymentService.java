package com.paymentflow.payment.service;

import com.paymentflow.payment.data.CreatePaymentData;
import com.paymentflow.payment.data.PaymentStatus;
import com.paymentflow.payment.data.PublishStatus;
import com.paymentflow.payment.dto.CreatePaymentDTO;
import com.paymentflow.payment.entity.PaymentEntity;
import com.paymentflow.payment.entity.PublishPaymentEventEntity;
import com.paymentflow.payment.event.PaymentCreatedEvent;
import com.paymentflow.payment.repository.PaymentRepository;
import com.paymentflow.payment.repository.PublishPaymentEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PublishPaymentEventRepository publishPaymentEventRepository;

    public PaymentService(PaymentRepository paymentRepository, PublishPaymentEventRepository publishPaymentEventRepository) {
        this.paymentRepository = paymentRepository;
        this.publishPaymentEventRepository = publishPaymentEventRepository;
    }

    @Transactional
    public CreatePaymentDTO createPayment(CreatePaymentData createPaymentData, String key) {
        Optional<PaymentEntity> existingEntity = paymentRepository.findById(UUID.randomUUID());
        if (existingEntity.isPresent()) {
            PaymentEntity existingPayment = existingEntity.get();
            if (existingPayment.getAmount().compareTo(createPaymentData.getAmount()) == 0 && Objects.equals(existingPayment.getCurrency(), createPaymentData.getCurrency()) && existingPayment.getStatus() == createPaymentData.getStatus()) {
                convertToDTO(existingPayment);
            } else {
                throw new IllegalArgumentException("The existing payment with id " + key + " can't be modified ");
            }
        }
        PaymentEntity savedPayment = paymentRepository.save(convertDataToEntity(createPaymentData, key));
        UUID eventUid = UUID.randomUUID();
        publishPaymentEventRepository.save(createPublishPaymentEntity(eventUid, savedPayment));
        return convertToDTO(savedPayment);
    }

    private PublishPaymentEventEntity createPublishPaymentEntity(UUID eventUid, PaymentEntity savedPayment) {
        return new PublishPaymentEventEntity(eventUid, PublishStatus.PENDING, 1, savedPayment.getId(), Instant.now());
    }

    private PaymentCreatedEvent generatePaymentCreatedEvent(PaymentEntity savedPayment, UUID eventUid) {
        return new PaymentCreatedEvent(eventUid, getPaymentEventType(savedPayment.getStatus().name()), 1, savedPayment.getId(), savedPayment.getAmount(), savedPayment.getCurrency());
    }

    private String getPaymentEventType(String status) {
        if (PaymentStatus.SUCCESS.equals(PaymentStatus.valueOf(status))) {
            return "PAYMENT_CREATED";
        } else if (PaymentStatus.ON_HOLD.equals(PaymentStatus.valueOf(status))) {
            return "PAYMENT_ON_HOLD";
        } else {
            return "PAYMENT_FAILED";
        }
    }

    public CreatePaymentDTO getPaymentById(String id) {
        Optional<PaymentEntity> existingEntity = paymentRepository.findById(UUID.fromString(id));
        return existingEntity.map(this::convertToDTO).orElseThrow(() -> new IllegalArgumentException("Payment with given Id doesn't exist"));
    }

    private CreatePaymentDTO convertToDTO(PaymentEntity savedPayment) {
        return new CreatePaymentDTO(savedPayment.getId(), savedPayment.getAmount(), savedPayment.getCurrency(), savedPayment.getStatus().name(), savedPayment.getIdempotencyKey(), savedPayment.getCreatedAt());
    }

    private PaymentEntity convertDataToEntity(CreatePaymentData createPaymentData, String key) {
        return new PaymentEntity(createPaymentData.getAmount(), createPaymentData.getCurrency(), createPaymentData.getStatus(), key, Instant.now());
    }
}
