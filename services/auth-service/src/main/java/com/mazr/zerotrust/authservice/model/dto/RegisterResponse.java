package com.mazr.zerotrust.authservice.model.dto;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;

@Builder
public record RegisterResponse(
    UUID id,
    String email,
    String role,
    String department,
    Instant createdAt
) {
}
