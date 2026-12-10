package com.mazr.zerotrust.authservice.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Builder;

@Builder
public record WebAuthnRegistrationCompleteRequest(
    @NotBlank
    String mfaSessionToken,

    @NotBlank
    String credentialId,

    @NotNull
    byte[] publicKey,

    @NotBlank
    String signature,

    @NotBlank
    String deviceName,

    long signCount
) {
}
