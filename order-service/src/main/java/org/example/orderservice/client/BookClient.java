package org.example.orderservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;
@Component
public class BookClient {

    private final RestClient restClient;

    public BookClient(@Value("${libraryBackendUrl}") String libraryURL) {
        this.restClient = RestClient.builder()
                .baseUrl(libraryURL)
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
    }

    public Long getCorrectAmount(List<UUID> ids) {
        return restClient.post()
                .uri("/api/books/getAmount" )
                .body(ids)
                .retrieve()
                .body(Long.class);
    }
}
