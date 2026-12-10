package com.mazr.zerotrust.authservice.model.dto;

import lombok.Builder;

@Builder
public record MfaVerifyResponse(
    String message,
    String accessToken,
    String refreshToken
) {
}
