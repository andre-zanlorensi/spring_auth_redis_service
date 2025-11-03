package dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.AuthenticationFailedException;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordHandlerTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordHandler passwordHandler;

    @Test
    void checkIfMatches_shouldNotThrowException_whenPasswordsMatch() {
        User user = new User();
        user.setPassword("encodedPassword");
        String rawPassword = "rawPassword";

        when(passwordEncoder.matches(rawPassword, user.getPassword())).thenReturn(true);

        assertDoesNotThrow(() -> passwordHandler.checkIfMatches(user, rawPassword));
    }

    @Test
    void checkIfMatches_shouldThrowAuthenticationFailedException_whenPasswordsDoNotMatch() {
        User user = new User();
        user.setPassword("encodedPassword");
        String rawPassword = "wrongRawPassword";

        when(passwordEncoder.matches(rawPassword, user.getPassword())).thenReturn(false);

        assertThrows(AuthenticationFailedException.class, () -> passwordHandler.checkIfMatches(user, rawPassword));
    }
}