package dev.zanlorensi.auth_redis_service.adapter.service;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.AuthenticationFailedException;
import dev.zanlorensi.auth_redis_service.adapter.exceptions.UserNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.mapper.TokenMapper;
import dev.zanlorensi.auth_redis_service.application.dto.LoginResponse;
import dev.zanlorensi.auth_redis_service.application.dto.TokenDTO;
import dev.zanlorensi.auth_redis_service.application.dto.UserAuthRequest;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.infrastructure.config.JwtUtil;
import dev.zanlorensi.auth_redis_service.infrastructure.config.RedisProperties;
import dev.zanlorensi.auth_redis_service.infrastructure.redis.RegisTokenService;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators.ActiveUserValidator;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators.PasswordHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@EnableConfigurationProperties(RedisProperties.class)
public class UserAuthService {

    private static final long FIXED_LOGIN_TIME_MS = 150;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RegisTokenService regisTokenService;
    private final TokenMapper tokenMapper;
    private final PasswordHandler passwordHandler;
    private final ActiveUserValidator activeUserValidator;
    private final RedisProperties redisProperties;


    public LoginResponse login(UserAuthRequest request) {
        long startTime = System.currentTimeMillis();
        Optional<User> userFound = userService.findByEmail(request.email());
        User user;

        user = userFound.orElseGet(() -> creatFakeUserForSecurity(request));
        try {
            passwordHandler.checkIfMatches(user, request.password());
            if (user.isFake()) {
                log.warn("LOGIN FAIL: Email not found for: {}", request.email());
                throw new UserNotFoundException(request.email());
            }
            activeUserValidator.validate(user);
            TokenDTO tokenDTO = generateAndStoreToken(user);
            waitForFixedLoginTime(startTime);
            String accessToken = jwtUtil.generateToken(tokenDTO.getId());
            String refreshToken = jwtUtil.generateRefreshToken(tokenDTO.getId());
            return new LoginResponse(accessToken, refreshToken);
        } catch (RuntimeException e) {
            log.warn("LOGIN FAIL: User {} is inactive or other runtime error: {}", user.getEmail(), e.getMessage());
            waitForFixedLoginTime(startTime);
            throw e;
        }
    }

    public LoginResponse refreshToken(String refreshToken){
        if(!jwtUtil.validateToken(refreshToken)){
            log.warn("Invalid refresh token provided");
            throw new AuthenticationFailedException();
        }
        String tokenUUID = jwtUtil.extractUUID(refreshToken);
        TokenEntity tokenEntity = getEntityFromRedis(UUID.fromString(tokenUUID))
                .orElseThrow(AuthenticationFailedException::new);
        TokenDTO tokenDTO = tokenMapper.toDtoFromEntity(tokenEntity);
        regisTokenService.saveToken(tokenDTO);
        log.info("Refresh and extend session for token ID {}", tokenEntity.getId());
        String newAccessToken = jwtUtil.generateToken(tokenEntity.getId());
        String newRefreshToken = jwtUtil.generateRefreshToken(tokenEntity.getId());
        return new LoginResponse(newAccessToken, newRefreshToken);
    }

    private User creatFakeUserForSecurity(UserAuthRequest request) {
        String fakeHashPassword = passwordEncoder.encode(request.password() + "FAKE_SALT");
        return new User().builder()
                .password(fakeHashPassword)
                .id(UUID.randomUUID())
                .email(request.email())
                .role(Role.ROLE_USER)
                .isFake(true)
                .build();
    }

    private TokenDTO generateAndStoreToken(User user) {
        TokenDTO tokenDTO = tokenMapper.toDtoFromUser(user);
        regisTokenService.saveToken(tokenDTO);
        tokenDTO.setExpiration(redisProperties.duration());
        log.warn("HGETALL \"tokens:{}\"", tokenDTO.getId());
        return tokenDTO;
    }

    private void waitForFixedLoginTime(long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        if (duration < FIXED_LOGIN_TIME_MS) {
            try {
                Thread.sleep(FIXED_LOGIN_TIME_MS - duration);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public Optional<TokenEntity> getEntityFromRedis(UUID uuid) {
        return regisTokenService.getTokenEntityAsString(uuid);
    }
}
