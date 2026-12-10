package com.mazr.zerotrust.authservice.model.dto;

import java.util.UUID;

import lombok.Builder;

@Builder
public record WebAuthnAuthenticationResponse(
    String challenge,
    UUID userId
) {
}
