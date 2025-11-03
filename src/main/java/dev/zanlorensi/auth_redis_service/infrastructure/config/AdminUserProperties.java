package dev.zanlorensi.auth_redis_service.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.auth")
public record AdminUserProperties(
        String defaultEmail,
        String defaultPassword
) {
}
