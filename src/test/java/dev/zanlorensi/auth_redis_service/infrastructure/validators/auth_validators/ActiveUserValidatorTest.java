package dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators;

import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ActiveUserValidatorTest {

    @InjectMocks
    private ActiveUserValidator activeUserValidator;

    @Test
    void validate_shouldNotThrowException_whenUserIsActive() {
        User activeUser = new User();
        activeUser.setStatus(UserStatus.ACTIVE);

        assertDoesNotThrow(() -> activeUserValidator.validate(activeUser));
    }

    @Test
    void validate_shouldThrowIllegalArgumentException_whenUserIsInactive() {
        User inactiveUser = new User();
        inactiveUser.setStatus(UserStatus.INACTIVE);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> activeUserValidator.validate(inactiveUser));

        assertEquals("User is inactive", exception.getMessage());
    }
}