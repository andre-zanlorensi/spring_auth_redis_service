package dev.zanlorensi.auth_redis_service.application.usecase;

import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreateUserUseCase {

    private final UserRepository userRepository;
    private final List<Validator<User>> validators;

    public User execute(User user) {
        formatCPFWithOnlyNumbers(user);
        validators.forEach(validator -> validator.validate(user));
        return userRepository.save(user);
    }

    private void formatCPFWithOnlyNumbers(User user) {
        if (user.getCpf() != null && !user.getCpf().isBlank()) {
            user.setCpf(user.getCpf().replaceAll("[^\\d]", ""));
        }
    }
}
