package dev.zanlorensi.auth_redis_service.domain.entities;

import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.io.Serializable;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Data
@Builder
@RedisHash("tokens")
public class TokenEntity implements Serializable {
    @Id
    UUID id;
    String name;
    UUID userId;
    String password;
    String email;
    Role role;
    @CPF
    String cpf;
    @Enumerated(EnumType.STRING)
    UserStatus status;
    String realm;

    @TimeToLive(unit = TimeUnit.SECONDS)
    private Long expiration;

}
