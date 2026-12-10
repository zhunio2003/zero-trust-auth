package com.mazr.zerotrust.authservice.model.dto;

import jakarta.validation.constraints.NotBlank;

public record MfaVerifyRequest(
    @NotBlank
    String mfaSessionToken,

    @NotBlank
    String totpCode
) {
}
