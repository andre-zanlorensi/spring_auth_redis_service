package dev.zanlorensi.auth_redis_service.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RefreshTokenRequest(
        @NotNull
        @NotBlank
        String refreshToken
) {
}
