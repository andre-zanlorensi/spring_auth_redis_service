package dev.zanlorensi.auth_redis_service.infrastructure.security;

import dev.zanlorensi.auth_redis_service.adapter.mapper.UserMapper;
import dev.zanlorensi.auth_redis_service.adapter.service.UserService;
import dev.zanlorensi.auth_redis_service.application.usecase.CreateUserUseCase;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.infrastructure.config.AdminUserProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminInitializerTest {

    @Mock
    private UserService userService;

    @Mock
    private CreateUserUseCase createUserUseCase;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AdminUserProperties adminUserProperties;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminInitializer adminInitializer;

    @Test
    void run_shouldCreateAdminUser_whenItDoesNotExist() throws Exception {
        String adminEmail = "admin@test.com";
        String adminPassword = "password";

        when(adminUserProperties.defaultEmail()).thenReturn(adminEmail);
        when(adminUserProperties.defaultPassword()).thenReturn(adminPassword);
        when(userService.findByEmail(adminEmail)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(adminPassword)).thenReturn("encodedPassword");

        User user = new User();
        when(userMapper.toEntity(any())).thenReturn(user);

        adminInitializer.run();

        verify(userService).findByEmail(adminEmail);
        verify(passwordEncoder).encode(adminPassword);
        verify(userMapper).toEntity(any());
        verify(createUserUseCase).execute(user);
    }

    @Test
    void run_shouldNotCreateAdminUser_whenItAlreadyExists() throws Exception {
        String adminEmail = "admin@test.com";
        when(adminUserProperties.defaultEmail()).thenReturn(adminEmail);
        when(userService.findByEmail(adminEmail)).thenReturn(Optional.of(new User()));

        adminInitializer.run();

        verify(userService).findByEmail(adminEmail);
        verifyNoInteractions(passwordEncoder, userMapper, createUserUseCase);
    }

    @Test
    void run_shouldThrowRuntimeException_whenUserCreationFails() throws Exception {
        String adminEmail = "admin@test.com";
        String adminPassword = "password";

        when(adminUserProperties.defaultEmail()).thenReturn(adminEmail);
        when(adminUserProperties.defaultPassword()).thenReturn(adminPassword);
        when(userService.findByEmail(adminEmail)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(adminPassword)).thenReturn("encodedPassword");

        User user = new User();
        when(userMapper.toEntity(any())).thenReturn(user);
        doThrow(new RuntimeException("DB error")).when(createUserUseCase).execute(user);

        assertThrows(RuntimeException.class, () -> {
            adminInitializer.run();
        });

        verify(userService).findByEmail(adminEmail);
        verify(createUserUseCase).execute(user);
    }
}