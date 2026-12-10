package com.mazr.zerotrust.authservice.model.dto;

import lombok.Builder;

@Builder
public record TotpSetupResponse(
    String secret,
    String qrCodeUrl
) {
}
