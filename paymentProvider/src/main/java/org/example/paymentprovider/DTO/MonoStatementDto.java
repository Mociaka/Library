package org.example.paymentprovider.DTO;

public record  MonoStatementDto (
        String id,
        Long time,
        String description,
        Long amount,
        Long balance,
        String counterName,
        String comment,
        String receiptId
) {}
