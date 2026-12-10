package com.mazr.zerotrust.authservice.model.dto;

import lombok.Builder;

@Builder
public record LoginResponse(
    String mfaSessionToken,
    String mfaMethod
) {
}
