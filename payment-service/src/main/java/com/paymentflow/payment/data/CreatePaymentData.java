package com.paymentflow.payment.data;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class CreatePaymentData {
    @NotNull(message = "Id is required")
    private final UUID id;
    @NotNull(message = "Amount is required")
    @DecimalMin("0")
    private final BigDecimal amount;
    @NotNull(message = "Currency should be only 3 characters")
    @Size(min = 3, max = 3)
    private final String Currency;
    @NotNull(message = "Payment Status is required")
    private final PaymentStatus status;

    public CreatePaymentData(@Nonnull UUID id, @Nonnull BigDecimal amount, @Nonnull String currency, @Nonnull PaymentStatus status) {
        this.id = id;
        this.amount = amount;
        Currency = currency;
        this.status = status;
    }
}
