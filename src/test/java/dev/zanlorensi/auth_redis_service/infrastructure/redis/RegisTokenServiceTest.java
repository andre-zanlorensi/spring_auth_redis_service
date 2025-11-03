package dev.zanlorensi.auth_redis_service.infrastructure.redis;

import dev.zanlorensi.auth_redis_service.adapter.mapper.TokenMapper;
import dev.zanlorensi.auth_redis_service.adapter.repositories.TokenRepository;
import dev.zanlorensi.auth_redis_service.application.dto.TokenDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisTokenServiceTest {

    @Mock
    private TokenMapper mapper;

    @Mock
    private TokenRepository tokenRepository;

    @InjectMocks
    private RegisTokenService regisTokenService;

    @Test
    void saveToken_shouldMapAndSave() {
        UUID uuid = UUID.randomUUID();
        TokenDTO dto =  TokenDTO.builder()
                .id(uuid)
                .name("test")
                .userId(UUID.randomUUID())
                .password("password")
                .email("teste@teste.com")
                .role(Role.ROLE_ADMIN)
                .cpf("32318993033")
                .status(UserStatus.ACTIVE)
                .realm("realm")
                .expiration(100L)
                .build();

        TokenEntity tokenEntity = TokenEntity.builder()
                .id(uuid)
                .cpf("32318993033")
                .email("teste@teste.com")
                .realm("Realm")
                .role(Role.ROLE_ADMIN)
                .expiration(123L)
                .name("name")
                .password("password")
                .userId(UUID.randomUUID())
                .status(UserStatus.ACTIVE)
                .build();

        when(mapper.toEntity(dto)).thenReturn(tokenEntity);

        regisTokenService.saveToken(dto);

        verify(mapper).toEntity(dto);
        verify(tokenRepository).save(tokenEntity);
    }

    @Test
    void getTokenEntityAsString_shouldReturnEntityWhenFound() {
        UUID userId = UUID.randomUUID();
        TokenEntity tokenEntity = TokenEntity.builder()
                .id(userId)
                .cpf("32318993033")
                .email("teste@teste.com")
                .realm("Realm")
                .role(Role.ROLE_ADMIN)
                .expiration(123L)
                .name("name")
                .password("password")
                .userId(UUID.randomUUID())
                .status(UserStatus.ACTIVE)
                .build();
        when(tokenRepository.findById(userId)).thenReturn(Optional.of(tokenEntity));

        Optional<TokenEntity> result = regisTokenService.getTokenEntityAsString(userId);

        assertTrue(result.isPresent());
        assertEquals(tokenEntity, result.get());
        verify(tokenRepository).findById(userId);
    }

    @Test
    void getTokenEntityAsString_shouldReturnEmptyWhenNotFound() {
        UUID userId = UUID.randomUUID();
        when(tokenRepository.findById(userId)).thenReturn(Optional.empty());

        Optional<TokenEntity> result = regisTokenService.getTokenEntityAsString(userId);

        assertTrue(result.isEmpty());
        verify(tokenRepository).findById(userId);
    }
}
