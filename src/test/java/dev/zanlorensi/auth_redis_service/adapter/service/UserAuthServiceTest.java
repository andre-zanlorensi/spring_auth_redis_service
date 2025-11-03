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
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import dev.zanlorensi.auth_redis_service.infrastructure.config.JwtUtil;
import dev.zanlorensi.auth_redis_service.infrastructure.config.RedisProperties;
import dev.zanlorensi.auth_redis_service.infrastructure.redis.RegisTokenService;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators.ActiveUserValidator;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators.PasswordHandler;
import dev.zanlorensi.auth_redis_service.utill.UserTestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAuthServiceTest {
    private static long FIXED_LOGIN_TIME_MS = 150;
    @Mock
    private UserService userService;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RegisTokenService regisTokenService;
    @Mock
    private TokenMapper tokenMapper;
    @Mock
    private PasswordHandler passwordHandler;
    @Mock
    private ActiveUserValidator activeUserValidator;
    @Mock
    private RedisProperties redisProperties;

    @InjectMocks
    UserAuthService userAuthService;

    private UserAuthRequest userAuthRequest;
    private TokenDTO tokenDTO;
    private User user;


    @BeforeEach
    void setup() {
        this.userAuthRequest = new UserAuthRequest("teste@teste.com", "1234");
        this.user = new UserTestDataBuilder.UserBuilder().build();
        this.tokenDTO = TokenDTO.builder()
                .id(UUID.randomUUID())
                .name("test")
                .userId(user.getId())
                .password("password")
                .email("teste@teste.com")
                .role(Role.ROLE_ADMIN)
                .cpf("32318993033")
                .status(UserStatus.ACTIVE)
                .realm("realm")
                .expiration(100L)
                .build();
    }

    @Test
    @DisplayName("Must return a LoginResponse")
    void login() {
        Mockito.when(userService.findByEmail(userAuthRequest.email())).thenReturn(Optional.of(user));
        Mockito.doNothing().when(passwordHandler).checkIfMatches(user, userAuthRequest.password());
        Mockito.doNothing().when(activeUserValidator).validate(user);
        Mockito.when(tokenMapper.toDtoFromUser(user)).thenReturn(tokenDTO);
        Mockito.doNothing().when(regisTokenService).saveToken(tokenDTO);
        Mockito.when(jwtUtil.generateToken(tokenDTO.getId())).thenReturn("token");
        Mockito.when(jwtUtil.generateRefreshToken(tokenDTO.getId())).thenReturn("refreshToken");

        LoginResponse loginResponse = userAuthService.login(userAuthRequest);

        verify(userService, times(1)).findByEmail(userAuthRequest.email());
        verify(passwordHandler, times(1)).checkIfMatches(user, userAuthRequest.password());
        verify(activeUserValidator, times(1)).validate(user);
        verify(tokenMapper, times(1)).toDtoFromUser(user);
        verify(regisTokenService, times(1)).saveToken(tokenDTO);
        verify(jwtUtil, times(1)).generateToken(tokenDTO.getId());
        verify(jwtUtil, times(1)).generateRefreshToken(tokenDTO.getId());

        assertNotNull(loginResponse);
        assertNotNull(loginResponse.accessToken());
        assertNotNull(loginResponse.refreshToken());
        assertEquals("token", loginResponse.accessToken());
        assertEquals("refreshToken", loginResponse.refreshToken());
    }

    @Test
    @DisplayName("Must throw a UserNotFoundException")
    void throwUserNotFoundException() {
        User  fakeUser = this.user;
        fakeUser.setFake(true);
        when(userService.findByEmail(userAuthRequest.email())).thenReturn(Optional.of(fakeUser));
        doNothing().when(passwordHandler).checkIfMatches(fakeUser, userAuthRequest.password());
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
            userAuthService.login(userAuthRequest);
        });

        assertEquals("User not found with email: " + userAuthRequest.email(), exception.getMessage());
        verify(userService).findByEmail(userAuthRequest.email());
        verify(passwordHandler).checkIfMatches(fakeUser, userAuthRequest.password());
        verify(activeUserValidator, never()).validate(any(User.class));
        verify(tokenMapper, never()).toDtoFromUser(any(User.class));
        verify(regisTokenService, never()).saveToken(any(TokenDTO.class));
        verify(jwtUtil, never()).generateToken(any(UUID.class));
    }

    @Test
    @DisplayName("Return a new Login Response from RefreshToken")
    void refreshToken(){
        TokenEntity tokenEntity = TokenEntity.builder()
                .id(UUID.randomUUID())
                .name("test")
                .userId(user.getId())
                .password("password")
                .email("teste@teste.com")
                .role(Role.ROLE_ADMIN)
                .cpf("32318993033")
                .status(UserStatus.ACTIVE)
                .realm("realm")
                .expiration(100L)
                .build();
        String refreshToken = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI3YjM2OTg2OS01NmQ4LTQxMzMtYjgwMC05YTFlZTQ4Y2YyYjIiLCJpYXQiOjE3NjE2MDYwODksImV4cCI6MTc2MjMxMDg4OX0.p0sMbZYLh2wy-Njs0JwRJKJ2gTap5R3cnhdTqNDWzkLZRE1VUfb0LE2fMGs51eI5gocMYh-kHCzqABrAT6Le4g";
        Mockito.when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        Mockito.when(jwtUtil.extractUUID(refreshToken)).thenReturn("7b369869-56d8-4133-b800-9a1ee48cf2b2");
        Mockito.when(regisTokenService.getTokenEntityAsString(any(UUID.class))).thenReturn(Optional.of(tokenEntity));
        Mockito.when(tokenMapper.toDtoFromEntity(tokenEntity)).thenReturn(tokenDTO);
        Mockito.doNothing().when(regisTokenService).saveToken(tokenDTO);
        when(jwtUtil.generateToken(tokenEntity.getId())).thenReturn("token");
        Mockito.when(jwtUtil.generateRefreshToken(tokenEntity.getId())).thenReturn("refreshToken");

        LoginResponse loginResponse = userAuthService.refreshToken(refreshToken);

        verify(jwtUtil, times(1)).validateToken(refreshToken);
        verify(jwtUtil, times(1)).extractUUID(refreshToken);
        verify(regisTokenService, times(1)).getTokenEntityAsString(any(UUID.class));
        verify(tokenMapper, times(1)).toDtoFromEntity(tokenEntity);
        verify(regisTokenService, times(1)).saveToken(tokenDTO);
        verify(jwtUtil, times(1)).generateToken(tokenEntity.getId());
        verify(jwtUtil, times(1)).generateRefreshToken(tokenEntity.getId());

        assertNotNull(loginResponse);
        assertNotNull(loginResponse.accessToken());
        assertNotNull(loginResponse.refreshToken());
        assertEquals("token", loginResponse.accessToken());
        assertEquals("refreshToken", loginResponse.refreshToken());
    }

    @Test
    @DisplayName("When user is not found must delay the return and create a fake user")
    void createFakeUser(){

        String expectedPasswordToEncode = userAuthRequest.password() + "FAKE_SALT";
        ArgumentCaptor<User> userArgumentCaptor= ArgumentCaptor.forClass(User.class);
        when(userService.findByEmail(userAuthRequest.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(expectedPasswordToEncode)).thenReturn("fake-hashed-password");
        doNothing().when(passwordHandler).checkIfMatches(userArgumentCaptor.capture(), eq(userAuthRequest.password()));

        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {userAuthService.login(userAuthRequest);});

        assertEquals("User not found with email: "+ userAuthRequest.email(), exception.getMessage());

        User fakeUser= userArgumentCaptor.getValue();
        assertNotNull(fakeUser);
        assertTrue(fakeUser.isFake());
        assertEquals(userAuthRequest.email(), fakeUser.getEmail());
        assertEquals("fake-hashed-password", fakeUser.getPassword());
    }

    @Test
    @DisplayName("Returns an Exepetion when token is invalid")
    void refreshTokenReturnException(){

        String refreshToken = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI3YjM2OTg2OS01NmQ4LTQxMzMtYjgwMC05YTFlZTQ4Y2YyYjIiLCJpYXQiOjE3NjE2MDYwODksImV4cCI6MTc2MjMxMDg4OX0.p0sMbZYLh2wy-Njs0JwRJKJ2gTap5R3cnhdTqNDWzkLZRE1VUfb0LE2fMGs51eI5gocMYh-kHCzqABrAT6Le4g";
        Mockito.when(jwtUtil.validateToken(refreshToken)).thenReturn(false);

        AuthenticationFailedException exception = assertThrows(AuthenticationFailedException.class, () ->userAuthService.refreshToken(refreshToken));

        verify(jwtUtil).validateToken(refreshToken);
        assertEquals("Authentication failed", exception.getMessage());
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());

    }

    @Test
    @DisplayName("Login should take at least FIXED_LOGIN_TIME to prevent timing attack")
    void loginShouldHaveMinimumExecutionTime(){
        when(userService.findByEmail(userAuthRequest.email())).thenReturn(Optional.of(user));
        doNothing().when(passwordHandler).checkIfMatches(user,userAuthRequest.password());
        doNothing().when(activeUserValidator).validate(user);
        when(tokenMapper.toDtoFromUser(user)).thenReturn(tokenDTO);
        doNothing().when(regisTokenService).saveToken(tokenDTO);
        when(jwtUtil.generateToken(tokenDTO.getId())).thenReturn("token");
        when(jwtUtil.generateRefreshToken(tokenDTO.getId())).thenReturn("refreshToken");

        Instant start = Instant.now();
        userAuthService.login(userAuthRequest);
        Instant end = Instant.now();
        long duration = Duration.between(start, end).toMillis();

        long tolerance = 15;
        assertTrue(duration >= FIXED_LOGIN_TIME_MS - tolerance, "Execution time should be at least close to " +
                FIXED_LOGIN_TIME_MS + "ms to prevent timing attacks, but was "+ duration + "ms");
    }

    @Test
    @DisplayName("Login should handle InterruptedException and set the thread's interrupted flag")
    void login_whenThreadIsInterrupted_shouldSetInterruptedFlag() {
        when(userService.findByEmail(userAuthRequest.email())).thenReturn(Optional.of(user));
        doNothing().when(passwordHandler).checkIfMatches(user, userAuthRequest.password());
        doNothing().when(activeUserValidator).validate(user);
        when(tokenMapper.toDtoFromUser(user)).thenReturn(tokenDTO);
        doNothing().when(regisTokenService).saveToken(tokenDTO);
        when(jwtUtil.generateToken(any(UUID.class))).thenReturn("token");
        when(jwtUtil.generateRefreshToken(any(UUID.class))).thenReturn("refreshToken");

        Thread testThread = Thread.currentThread();
        Executors.newSingleThreadScheduledExecutor().schedule(testThread::interrupt, 50, TimeUnit.MILLISECONDS);

        userAuthService.login(userAuthRequest);

        assertTrue(Thread.currentThread().isInterrupted(), "Thread should be in an interrupted state after the operation");

    }
    
    @Test
    @DisplayName("Login should not add delay if execution already exceeds fixed time")
    void login_whenExecutionIsSlow_shouldNotAddExtraDelay() {
        long simulatedDelay = FIXED_LOGIN_TIME_MS + 50;

        when(userService.findByEmail(userAuthRequest.email())).thenReturn(Optional.of(user));
        doAnswer(invocation -> {
            Thread.sleep(simulatedDelay);
            return null;
        }).when(passwordHandler).checkIfMatches(user, userAuthRequest.password());

        doNothing().when(activeUserValidator).validate(user);
        when(tokenMapper.toDtoFromUser(user)).thenReturn(tokenDTO);
        doNothing().when(regisTokenService).saveToken(tokenDTO);
        when(jwtUtil.generateToken(any(UUID.class))).thenReturn("token");
        when(jwtUtil.generateRefreshToken(any(UUID.class))).thenReturn("refreshToken");

        Instant start = Instant.now();
        userAuthService.login(userAuthRequest);
        Instant end = Instant.now();
        long duration = Duration.between(start, end).toMillis();

        assertTrue(duration >= simulatedDelay, "Duration should be at least the simulated delay.");
        assertTrue(duration < simulatedDelay + 50, "Duration should not include the extra fixed time sleep.");
    }


    @Test
    @DisplayName(" Should return IllegalArgumentException when email is invalid ")
    void shouldreturnIllegalArgumentExceptionwhenemailIsInvalid(){

        IllegalArgumentException exception= assertThrows(IllegalArgumentException.class, () -> new UserAuthRequest("testegmail", "1234"));

        assertEquals("The email must include a valid domain. Ex: @gmail.com.", exception.getMessage());

    }
}