package com.paymentflow.payment.service;

import com.paymentflow.payment.data.CreatePaymentData;
import com.paymentflow.payment.dto.CreatePaymentDTO;
import com.paymentflow.payment.entity.PaymentEntity;
import com.paymentflow.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public CreatePaymentDTO createPayment(CreatePaymentData createPaymentData, String key) {
        Optional<PaymentEntity> existingEntity = paymentRepository.findById(createPaymentData.getId());
        if (existingEntity.isPresent()) {
            PaymentEntity existingPayment = existingEntity.get();
            if (existingPayment.getAmount().compareTo(createPaymentData.getAmount()) == 0 && Objects.equals(existingPayment.getCurrency(), createPaymentData.getCurrency()) && Objects.equals(existingPayment.getStatus(), createPaymentData.getStatus().name())) {
                convertToDTO(existingPayment);
            } else {
                throw new IllegalArgumentException("The existing payment with id " + createPaymentData.getId() + " can't be modified ");
            }
        }
        PaymentEntity savedPayment = paymentRepository.save(convertDataToEntity(createPaymentData, key));
        return convertToDTO(savedPayment);
    }

    public CreatePaymentDTO getPaymentById(String id) {
        Optional<PaymentEntity> existingEntity = paymentRepository.findById(UUID.fromString(id));
        return existingEntity.map(this::convertToDTO).orElseThrow(() -> new IllegalArgumentException("Payment with given Id doesn't exist"));
    }

    private CreatePaymentDTO convertToDTO(PaymentEntity savedPayment) {
        return new CreatePaymentDTO(savedPayment.getId(), savedPayment.getAmount(), savedPayment.getCurrency(), savedPayment.getStatus(), savedPayment.getIdempotencyKey(), savedPayment.getCreatedAt());
    }

    private PaymentEntity convertDataToEntity(CreatePaymentData createPaymentData, String key) {
        return new PaymentEntity(createPaymentData.getId(), createPaymentData.getAmount(), createPaymentData.getCurrency(), createPaymentData.getStatus().name(), key, Instant.now());
    }
}
