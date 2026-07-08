package com.pulsepay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull @DecimalMin("0.50") BigDecimal amount,
        @NotBlank String cardNumber,
        @NotBlank String expMonth,
        @NotBlank String expYear,
        @NotBlank String cvc,
        String description
) {}
