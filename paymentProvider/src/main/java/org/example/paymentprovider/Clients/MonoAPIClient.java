package org.example.paymentprovider.Clients;

import org.example.paymentprovider.DTO.MonoStatementDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

@Component
public class MonoAPIClient {

    private final RestClient restClient;
    private final String accountId;

    public MonoAPIClient(@Value("${monoapitoken}") String token
                        ,@Value("${clientid}") String accountId
                         ) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.monobank.ua")
                .defaultHeader("X-Token", token)
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
        this.accountId = accountId;
    }

    public List<MonoStatementDto> getStatements(

            Instant from,
            Instant to
    ) {
        return restClient.get()
                .uri("/personal/statement/{account}/{from}/{to}",
                        accountId,
                        from.getEpochSecond(),
                        to.getEpochSecond())
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});
    }
}
