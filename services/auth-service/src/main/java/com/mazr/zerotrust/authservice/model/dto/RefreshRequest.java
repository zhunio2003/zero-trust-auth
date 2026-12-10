package com.mazr.zerotrust.authservice.model.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(

    @NotBlank(message = "The REFRESH TOKEN is required")
    String refreshToken
) {
}
