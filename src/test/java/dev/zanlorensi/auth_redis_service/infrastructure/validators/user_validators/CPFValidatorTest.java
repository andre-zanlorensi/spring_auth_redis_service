package dev.zanlorensi.auth_redis_service.infrastructure.validators.user_validators;

import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.exception.DuplicateCPFUserException;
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
class CPFValidatorTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CPFValidator cpfValidator;

    @Test
    void validate_shouldNotThrowException_whenCpfIsUnique() {
        User user = new User();
        user.setCpf("12345678901");

        when(userRepository.findByCpf(user.getCpf())).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> cpfValidator.validate(user));
    }

    @Test
    void validate_shouldThrowDuplicateCPFUserException_whenCpfExists() {
        User user = new User();
        user.setCpf("12345678901");

        when(userRepository.findByCpf(user.getCpf())).thenReturn(Optional.of(new User()));

        assertThrows(DuplicateCPFUserException.class, () -> cpfValidator.validate(user));
    }
}