package dev.zanlorensi.auth_redis_service.application.dto;

import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

@Getter
@Setter
@Builder
public class TokenDTO {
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
    private Long expiration;
}
