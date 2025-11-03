package dev.zanlorensi.auth_redis_service.adapter.exceptions;

import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.AbstractApiException;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends AbstractApiException {
    public UserNotFoundException(String email) {
       super(HttpStatus.NOT_FOUND, "User not found with email: " + email);
    }
}
