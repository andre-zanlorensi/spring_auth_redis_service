package dev.zanlorensi.auth_redis_service.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "redis")
public record RedisProperties(
        long duration
) {
}
