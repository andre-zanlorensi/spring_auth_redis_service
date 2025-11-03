package dev.zanlorensi.auth_redis_service.infrastructure.validators.user_validators;

import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.exception.DuplicateEmailUserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailValidatorTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmailValidator emailValidator;

    @Test
    void validate_shouldNotThrowException_whenEmailIsUnique() {
        User user = new User();
        user.setEmail("test@example.com");

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> emailValidator.validate(user));
    }

    @Test
    void validate_shouldThrowDuplicateEmailUserException_whenEmailExists() {
        User user = new User();
        user.setEmail("test@example.com");

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(new User()));

        assertThrows(DuplicateEmailUserException.class, () -> emailValidator.validate(user));
    }
}