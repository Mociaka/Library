package org.example.librarybackend.DTO;

public record KeycloakTokenResponse(
        String access_token,
        Long expires_in
) {}