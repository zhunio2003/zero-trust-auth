package com.mazr.zerotrust.authservice.model.dto;

import jakarta.validation.constraints.NotBlank;

public record WebAuthnAuthenticationRequest(
    @NotBlank
    String mfaSessionToken
) {
}
