package org.example.orderservice.client;

import org.example.orderservice.DTO.StartTransactionDto;
import org.example.orderservice.DTO.StartTransactionResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

@Component
public class PaymentClient {
    private final RestClient restClient;

    public PaymentClient(@Value("${paymentUrl}") String paymentURL) {
        this.restClient = RestClient.builder()
                .baseUrl(paymentURL)
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
    }

    public StartTransactionResponseDto pay(StartTransactionDto startTransactionDto) {
        return restClient.post()
                .uri("/api/payment/start_transaction")
                .body(startTransactionDto)
                .retrieve()
                .body(StartTransactionResponseDto.class);
    }

    public String getPublicKey(){
        return restClient.get()
                .uri("/api/payment/security/public-key")
                .retrieve()
                .body(String.class);
    }


}
