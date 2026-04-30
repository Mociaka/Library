package org.example.librarybackend.config;

import org.example.librarybackend.service.KeycloakTokenService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient(KeycloakTokenService tokenService) {
        return WebClient.builder()
                .filter((request, next) -> {
                    ClientRequest newRequest = ClientRequest.from(request)
                            .header("Authorization", "Bearer " + tokenService.getToken())
                            .build();
                    return next.exchange(newRequest);
                })
                .build();
    }
}