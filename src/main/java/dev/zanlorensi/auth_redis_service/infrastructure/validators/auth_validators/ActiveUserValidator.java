package dev.zanlorensi.auth_redis_service.infrastructure.validators.auth_validators;

import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import org.springframework.stereotype.Service;

@Service
public class ActiveUserValidator {

    public void validate(User user) {
        if (user.getStatus().equals(UserStatus.INACTIVE)) {
            throw new IllegalArgumentException("User is inactive");
        }
    }
}
