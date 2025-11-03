package dev.zanlorensi.auth_redis_service.infrastructure.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtUtil {

    private SecretKey jwtSecretKey;
    private final JwtProperties jwtProperties;


    @PostConstruct
    void init() {
        this.jwtSecretKey = Keys.hmacShaKeyFor(jwtProperties.jwtSecret().getBytes(StandardCharsets.UTF_8));
        log.info("JWT secret key initialized.");
    }

    public String generateToken(UUID entityUUID) {
        Objects.requireNonNull(entityUUID, "UUID cant be null");
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.tokenDuration());
        return Jwts.builder()
                .subject(entityUUID.toString())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(jwtSecretKey, Jwts.SIG.HS512)
                .compact();
    }

    public String generateRefreshToken(UUID entityUUID) {
        Objects.requireNonNull(entityUUID, "UUID can't be null");
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.refreshTokenDuration());
        return Jwts.builder()
                .subject(entityUUID.toString())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(jwtSecretKey, Jwts.SIG.HS512)
                .compact();
    }

    public String extractUUID(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("Error extracting UUID from token: {}", e.getMessage());
            return null;
        }
    }


    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    private Claims getClaims(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(jwtSecretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractJwtFromHeader(String authorizationHeader) {
        return authorizationHeader.substring(7);
    }
}