package com.mazr.zerotrust.authservice.model.dto;

import jakarta.validation.constraints.NotBlank;

public record TotpSetupRequest(
    @NotBlank
    String mfaSessionToken
) {
}
