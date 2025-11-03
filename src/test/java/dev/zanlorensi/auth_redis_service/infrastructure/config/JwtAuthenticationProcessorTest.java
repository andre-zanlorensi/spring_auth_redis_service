package dev.zanlorensi.auth_redis_service.infrastructure.config;

import dev.zanlorensi.auth_redis_service.adapter.repositories.TokenRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationProcessorTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private TokenRepository tokenRepository;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private JwtAuthenticationProcessor jwtAuthenticationProcessor;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticate_shouldReturnTrueAndSetSecurityContext_whenTokenIsValid() {
        String jwt = "valid.jwt.token";
        UUID entityId = UUID.randomUUID();
        TokenEntity tokenEntity = TokenEntity.builder()
                .id(entityId)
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

        when(jwtUtil.validateToken(jwt)).thenReturn(true);
        when(jwtUtil.extractUUID(jwt)).thenReturn(entityId.toString());
        when(tokenRepository.findById(entityId)).thenReturn(Optional.of(tokenEntity));

        boolean result = jwtAuthenticationProcessor.authenticate(jwt, request);

        assertTrue(result);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(entityId.toString(), SecurityContextHolder.getContext().getAuthentication().getName());
        verify(tokenRepository).findById(entityId);
    }

    @Test
    void authenticate_shouldReturnFalse_whenJwtIsInvalid() {
        String jwt = "invalid.jwt.token";
        when(jwtUtil.validateToken(jwt)).thenReturn(false);

        boolean result = jwtAuthenticationProcessor.authenticate(jwt, request);

        assertFalse(result);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(tokenRepository, never()).findById(any());
    }

    @Test
    void authenticate_shouldReturnFalse_whenTokenNotFoundInRepository() {
        String jwt = "valid.jwt.token.not.in.db";
        UUID entityId = UUID.randomUUID();

        when(jwtUtil.validateToken(jwt)).thenReturn(true);
        when(jwtUtil.extractUUID(jwt)).thenReturn(entityId.toString());
        when(tokenRepository.findById(entityId)).thenReturn(Optional.empty());

        boolean result = jwtAuthenticationProcessor.authenticate(jwt, request);

        assertFalse(result);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void authenticate_shouldReturnFalse_whenAnyExceptionOccurs() {
        String jwt = "valid.jwt.token";
        when(jwtUtil.validateToken(jwt)).thenReturn(true);
        when(jwtUtil.extractUUID(jwt)).thenThrow(new RuntimeException("Extraction error"));

        boolean result = jwtAuthenticationProcessor.authenticate(jwt, request);

        assertFalse(result);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}