package com.paymentflow.payment.event;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentCreatedEvent(@JsonProperty(required = true) UUID eventId,
                                  @JsonProperty(required = true) String eventType,
                                  @JsonProperty Integer schemaVersion,
                                  @JsonProperty(required = true) UUID paymentId,
                                  @JsonProperty(required = true) BigDecimal amount,
                                  @JsonProperty(required = true) String currency) {
}
