package com.mazr.zerotrust.authservice.model.dto;

import lombok.Builder;

@Builder
public record WebAuthnRegistrationResponse(
    String message
) {
}
