package org.example.librarybackend.service;

import org.example.librarybackend.DTO.KeycloakTokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class KeycloakTokenService {

    private final WebClient webClient;

    @Value("${keycloak.token-url}")
    private String tokenUrl;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private String accessToken;
    private long expiresAt;

    public KeycloakTokenService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public synchronized String getToken() {
        if (accessToken == null || System.currentTimeMillis() > expiresAt) {
            fetchToken();
        }
        return accessToken;
    }

    private void fetchToken() {
        KeycloakTokenResponse response = webClient.post()
                .uri(tokenUrl)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .bodyValue("grant_type=client_credentials" +
                        "&client_id=" + clientId +
                        "&client_secret=" + clientSecret)
                .retrieve()
                .bodyToMono(KeycloakTokenResponse.class)
                .block();

        this.accessToken = response.access_token();
        System.out.println(accessToken);
        // мінус 10 сек щоб не словити expire
        this.expiresAt = System.currentTimeMillis()
                + (response.expires_in() - 10) * 1000;
    }
}