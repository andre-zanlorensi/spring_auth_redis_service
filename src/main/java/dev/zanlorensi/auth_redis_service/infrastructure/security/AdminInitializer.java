package dev.zanlorensi.auth_redis_service.infrastructure.security;

import dev.zanlorensi.auth_redis_service.adapter.mapper.UserMapper;
import dev.zanlorensi.auth_redis_service.adapter.service.UserService;
import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.application.usecase.CreateUserUseCase;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import dev.zanlorensi.auth_redis_service.infrastructure.config.AdminUserProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(AdminUserProperties.class)
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CreateUserUseCase createUserUseCase;
    private final UserMapper userMapper;
    private final AdminUserProperties adminUserProperties;
    private final PasswordEncoder passwordEncoder;


    @Override
    public void run(String... args) {
        validateUserExists(this.adminUserProperties.defaultEmail(), this.adminUserProperties.defaultPassword());
    }

    private void validateUserExists(String adminEmailUser, String adminPassword) {
        if (userService.findByEmail(adminEmailUser).isEmpty()) {
            try {
                User user = createUser(adminEmailUser, adminPassword);
                createUserUseCase.execute(user);
            } catch (Exception e) {
                throw new RuntimeException("Could not create default admin user: " + e.getMessage());
            }
        }
    }

    private User createUser(String adminEmail, String adminPassword) {
        UserDTO userDTO = new UserDTO("Admin User",
                passwordEncoder.encode(adminPassword),
                adminEmail,
                Role.ROLE_ADMIN,
                "08391364984",
                UserStatus.ACTIVE,
                "ADMIN_DEFAULT");
        return userMapper.toEntity(userDTO);
    }
}