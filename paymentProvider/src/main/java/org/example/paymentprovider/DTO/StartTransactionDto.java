package org.example.paymentprovider.DTO;

public record StartTransactionDto(
        Long id,
        Long amount,
        String callbackUrl,
        String returnUrl
) {
}
