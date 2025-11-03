package dev.zanlorensi.auth_redis_service.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

@Configuration
@EnableRedisRepositories(basePackages = "dev.zanlorensi.auth_redis_service.infrastructure.redis")
public class RedisRepositoryConfig {
}
