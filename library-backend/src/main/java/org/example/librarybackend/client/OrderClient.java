package org.example.librarybackend.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Service
public class OrderClient {

    private final WebClient webClient;
    @Value("${orderServiceUrl}")
    private String orderServiceUrl;

    public OrderClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public boolean hasPurchased(String  userId, UUID bookId) {
        return webClient.get()
                .uri(orderServiceUrl + "/api/orders/check?userId={userId}&bookId={bookId}",
                        userId, bookId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();
    }
}