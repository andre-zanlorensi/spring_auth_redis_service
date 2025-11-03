package dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.AuthenticationFailedException;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PasswordHandler {

    private final PasswordEncoder passwordEncoder;

    public void checkIfMatches(User user, String rawPassword) {
        if(!passwordEncoder.matches(rawPassword, user.getPassword())){
            log.warn("Password does not match");
            throw new AuthenticationFailedException();
        }

    }
}
