package com.kuleshov.userservice.dto;

import java.time.LocalDateTime;

public record PaymentCardResponse(
        Long id,
        String cardNumber,
        String expiryDate,
        Boolean active,
        Long userId
) {}