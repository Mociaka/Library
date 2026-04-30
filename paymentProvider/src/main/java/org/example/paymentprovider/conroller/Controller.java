package org.example.paymentprovider.conroller;

import org.example.paymentprovider.Clients.MonoAPIClient;
import org.example.paymentprovider.DTO.StartTransactionDto;
import org.example.paymentprovider.etc.Mapper;
import org.example.paymentprovider.models.Transaction;
import org.example.paymentprovider.services.TransactionService;
import org.example.paymentprovider.services.MonoStatementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController()
@RequestMapping("/api/payment")
public class Controller {

    private final MonoAPIClient monoAPIClient;
    private final MonoStatementService monoStatementService;
    private final TransactionService transactionService;

    @Value("${paymentProviderUrl}")
    private String paymentProviderUrl;

    @Autowired
    public Controller(MonoAPIClient monoAPIClient, MonoStatementService monoStatementService, TransactionService transactionService) {
        this.monoAPIClient = monoAPIClient;
        this.monoStatementService = monoStatementService;
        this.transactionService = transactionService;
    }

    @PostMapping("/start_transaction")
    public ResponseEntity<Map<String, String>>  createTransaction(@RequestBody StartTransactionDto startTransactionDto) {

        Transaction transactionById = transactionService.getTransactionById(startTransactionDto.id());
        if (transactionById != null) {
            return ResponseEntity.ok(Map.of("payment_url",paymentProviderUrl +"/api/payment/pay?id=" + startTransactionDto.id()));
        }
        Transaction transaction = transactionService.creat(Mapper.DTOtoTransaction(startTransactionDto));


        return ResponseEntity.ok(Map.of("payment_url",paymentProviderUrl +"/api/payment/pay?id=" + transaction.getId()));
    }


}
