package com.pulsepay.dto;

import com.pulsepay.entity.enums.RecurringInterval;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RecurringPaymentRequest(
        @NotNull @DecimalMin("0.50") BigDecimal amount,
        @NotNull RecurringInterval interval,
        @NotBlank String cardNumber,
        @NotBlank String expMonth,
        @NotBlank String expYear,
        @NotBlank String cvc
) {}
