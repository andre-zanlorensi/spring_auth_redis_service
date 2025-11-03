package dev.zanlorensi.auth_redis_service.infrastructure.validators.user_validators;

import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.exception.DuplicateEmailUserException;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailValidator implements Validator<User> {

    private final UserRepository userRepository;

    @Override
    public void validate(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new DuplicateEmailUserException("Email already in use: " + user.getEmail());
        }
    }
}
