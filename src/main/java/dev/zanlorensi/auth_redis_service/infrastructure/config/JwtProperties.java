package dev.zanlorensi.auth_redis_service.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record JwtProperties(
        @NotBlank String jwtSecret,
        @Positive long tokenDuration,
        @Positive long refreshTokenDuration
) {
}