package org.example.paymentprovider.etc;

import org.example.paymentprovider.DTO.CallbackTransactionResponse;
import org.example.paymentprovider.DTO.MonoStatementDto;
import org.example.paymentprovider.DTO.StartTransactionDto;
import org.example.paymentprovider.models.MonoStatement;
import org.example.paymentprovider.models.Transaction;

public class Mapper {
//    public static MonoStatementDto MonoStatementToDTO(MonoStatement monoStatement) {
//        new MonoStatementDto()
//    }

    public static Transaction DTOtoTransaction(StartTransactionDto dto) {
        return new Transaction(null, dto.id(), dto.amount(), null, dto.callbackUrl(), dto.returnUrl());
    }

    public static MonoStatement DTOtoMonoStatement(MonoStatementDto dto) {
        return  new MonoStatement(
                dto.id(),
                dto.time(),
                dto.description(),
                dto.amount(),
                dto.balance(),
                dto.counterName(),
                dto.comment(),
                dto.receiptId()
        );
    }

    public static CallbackTransactionResponse transactionToCallbackTransactionResponse(Transaction transaction, String jwt) {
        return new CallbackTransactionResponse(transaction.getId(), transaction.getAmount(), transaction.getTransactionStatus(),jwt );
    }
}
