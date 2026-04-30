package org.example.orderservice.DTO;

public record StartTransactionDto(
        Long id,
        Long amount,
        String callbackUrl,
        String returnUrl
) {
}