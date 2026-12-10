package com.mazr.zerotrust.authservice.model.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Builder;

@Builder
public record WebAuthnAuthenticationCompleteRequest(
    @NotBlank
    String mfaSessionToken,

    @NotBlank
    String credentialId,

    @NotBlank
    String signature,

    long signCount
) {
}
