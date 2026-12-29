package com.paymentflow.payment.data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class CreatePaymentData {
    @NotNull(message = "Amount is required")
    @DecimalMin("0")
    private final BigDecimal amount;
    @NotNull(message = "Currency should be only 3 characters")
    @Size(min = 3, max = 3)
    private final String currency;
    @NotNull(message = "Payment Status is required")
    private final PaymentStatus status;
}
