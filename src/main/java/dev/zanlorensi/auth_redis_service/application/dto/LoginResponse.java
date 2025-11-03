package dev.zanlorensi.auth_redis_service.application.dto;

public record LoginResponse(
        String accessToken, String refreshToken
) {
}
