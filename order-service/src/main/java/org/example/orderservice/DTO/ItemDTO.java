package org.example.orderservice.DTO;

import java.util.UUID;

public record ItemDTO(
        UUID id,
        String name,
        Long price
) {}
