package dev.zanlorensi.auth_redis_service.adapter.mapper;

import dev.zanlorensi.auth_redis_service.application.dto.TokenDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TokenMapperTest {

    @Autowired
    private TokenMapper tokenMapper;

    private TokenEntity tokenEntity;
    private TokenDTO tokenDTO;
    private UUID uuid = UUID.randomUUID();

    @BeforeEach
    void setup(){
        this.tokenEntity = TokenEntity.builder()
                .id(uuid)
                .name("Teste")
                .email("teste@test.com")
                .password("password")
                .userId(UUID.randomUUID())
                .role(Role.ROLE_USER)
                .status(UserStatus.ACTIVE)
                .expiration(1800L)
                .cpf("32318993033")
                .realm("Realm")
                .build();

        this.tokenDTO = TokenDTO.builder()
                .id(uuid)
                .name("Teste")
                .email("teste@test.com")
                .password("password")
                .userId(UUID.randomUUID())
                .role(Role.ROLE_USER)
                .status(UserStatus.ACTIVE)
                .expiration(1800L)
                .cpf("32318993033")
                .realm("Realm")
                .build();
    }

    @Test
    @DisplayName("Should map TokenDTO to TokenEntity")
    void testMapToEntity() {
        TokenEntity entity = tokenMapper.toEntity(tokenDTO);
        assertTrue(Objects.nonNull(entity));
        assertEquals(tokenDTO.getId(), entity.getId());
        assertEquals(tokenDTO.getName(), entity.getName());
        assertEquals(tokenDTO.getEmail(), entity.getEmail());
        assertEquals(tokenDTO.getPassword(), entity.getPassword());
        assertEquals(tokenDTO.getExpiration(), entity.getExpiration());
    }

    @Test
    @DisplayName("Should return null when Entity is null")
    void returnNullWhenEntityIsNull(){
        TokenEntity entity = tokenMapper.toEntity(null);
        assertTrue(Objects.isNull(entity));
    }


    @Test
    @DisplayName("Should map TokenEntity to TokenDTO")
    void testMapToDto(){
        TokenDTO dto = tokenMapper.toDtoFromEntity(tokenEntity);
        assertTrue(Objects.nonNull(dto));
        assertEquals(tokenEntity.getId(), dto.getId());
        assertEquals(tokenEntity.getName(), dto.getName());
        assertEquals(tokenEntity.getEmail(), dto.getEmail());
        assertEquals(tokenEntity.getPassword(), dto.getPassword());
    }

    @Test
    @DisplayName("Should return Null when Dto is null")
    void returnNullWhenDtoIsNull() {
        TokenDTO dto = tokenMapper.toDtoFromEntity(null);
        assertTrue(Objects.isNull(dto));
    }

    @Test
    @DisplayName("Should return TokenDTO from User")
    void returnTokenDTOFromUser(){
        User user = User.builder()
                .id(uuid)
                .name("Teste")
                .email("teste@test.comR")
                .realm("teste")
                .password("password")
                .role(Role.ROLE_ADMIN)
                .cpf("32318993033")
                .status(UserStatus.ACTIVE)
                .build();
        TokenDTO dto = tokenMapper.toDtoFromUser(user);
        assertTrue(Objects.nonNull(dto));
        assertEquals(dto.getId(),user.getId());
        assertEquals(dto.getName(),user.getName());
        assertEquals(dto.getEmail(),user.getEmail());
    }

    @Test
    @DisplayName("Should return Null when User is null")
    void returnNullWhenUserIsNull(){
        TokenDTO dto = tokenMapper.toDtoFromUser(null);
        assertTrue(Objects.isNull(dto));

    }

}