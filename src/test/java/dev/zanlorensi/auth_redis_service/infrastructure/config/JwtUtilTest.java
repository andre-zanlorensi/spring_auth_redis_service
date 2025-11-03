package dev.zanlorensi.auth_redis_service.infrastructure.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private final String secureKey = "a-super-secure-and-long-secret-key-that-is-used-for-hs512-tests-a-super-secure-and-long-secret-key-that-is-used-for-hs512-tests";

    @BeforeEach
    void setUp() {
        JwtProperties jwtProperties = new JwtProperties(
                secureKey,
                3600000L,
                86400000L
        );
        jwtUtil = new JwtUtil(jwtProperties);
        jwtUtil.init();
    }

    @Test
    void generateToken_shouldCreateValidToken() {
        UUID userId = UUID.randomUUID();
        String token = jwtUtil.generateToken(userId);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(userId.toString(), jwtUtil.extractUUID(token));
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void generateToken_shouldThrowExceptionForNullUUID() {
        assertThrows(NullPointerException.class, () -> jwtUtil.generateToken(null));
    }

    @Test
    void generateRefreshToken_shouldCreateValidToken() {
        UUID userId = UUID.randomUUID();
        String refreshToken = jwtUtil.generateRefreshToken(userId);

        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
        assertEquals(userId.toString(), jwtUtil.extractUUID(refreshToken));
        assertTrue(jwtUtil.validateToken(refreshToken));
    }

    @Test
    void extractUUID_shouldReturnCorrectUUID() {
        UUID userId = UUID.randomUUID();
        String token = jwtUtil.generateToken(userId);
        String extractedUUID = jwtUtil.extractUUID(token);

        assertEquals(userId.toString(), extractedUUID);
    }

    @Test
    void extractUUID_shouldReturnNullForInvalidToken() {
        String invalidToken = "invalid.token.string";
        String extractedUUID = jwtUtil.extractUUID(invalidToken);

        assertNull(extractedUUID);
    }

    @Test
    void validateToken_shouldReturnFalseForInvalidToken() {
        String invalidToken = "invalid.token.string";
        assertFalse(jwtUtil.validateToken(invalidToken));
    }

    @Test
    void validateToken_shouldReturnFalseForExpiredToken() throws InterruptedException {
        JwtProperties shortLivedProperties = new JwtProperties(
                secureKey,
                1L,
                86400000L
        );
        JwtUtil shortLivedJwtUtil = new JwtUtil(shortLivedProperties);
        shortLivedJwtUtil.init();

        String token = shortLivedJwtUtil.generateToken(UUID.randomUUID());

        Thread.sleep(50);

        assertFalse(shortLivedJwtUtil.validateToken(token));
    }

    @Test
    void extractJwtFromHeader_shouldReturnTokenString() {
        String token = "somejwttokenstring";
        String header = "Bearer " + token;
        String extractedToken = jwtUtil.extractJwtFromHeader(header);

        assertEquals(token, extractedToken);
    }
}