package com.kuleshov.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PaymentCardCreateRequest (
        @NotBlank(message = "Card number is required")
        @Pattern(regexp = "\\d{16}", message = "Card number contains 16 digits")
        String number,

        @NotBlank(message = "Name is required")
        String holderName,

        @NotBlank(message = "Expire date is required")
        @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "Format : MM/YY")
        String expiryDate,

        @NotNull
        Long userId
) {}
