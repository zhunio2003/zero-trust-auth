package com.mazr.zerotrust.authservice.model.dto;

import java.util.UUID;

import lombok.Builder;

@Builder
public record WebAuthnRegistrationInitResponse(
    String challenge,
    UUID userId
) {
}
