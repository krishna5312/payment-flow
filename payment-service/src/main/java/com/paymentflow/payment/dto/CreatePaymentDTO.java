package com.paymentflow.payment.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreatePaymentDTO(UUID id, BigDecimal amount, String currency, String status, String idempotencyKey,
                               Instant createdAt) {
}
