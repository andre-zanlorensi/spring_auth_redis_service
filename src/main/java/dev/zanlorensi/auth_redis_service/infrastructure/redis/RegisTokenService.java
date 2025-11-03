package dev.zanlorensi.auth_redis_service.infrastructure.redis;

import dev.zanlorensi.auth_redis_service.adapter.mapper.TokenMapper;
import dev.zanlorensi.auth_redis_service.adapter.repositories.TokenRepository;
import dev.zanlorensi.auth_redis_service.application.dto.TokenDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegisTokenService {

    private final TokenMapper mapper;
    private final TokenRepository tokenRepository;


    public void saveToken(TokenDTO dto) {
        TokenEntity tokenEntity = mapper.toEntity(dto);
        tokenRepository.save(tokenEntity);
    }

    public Optional<TokenEntity> getTokenEntityAsString(UUID uuid) {
       return tokenRepository.findById(uuid);
    }
}
