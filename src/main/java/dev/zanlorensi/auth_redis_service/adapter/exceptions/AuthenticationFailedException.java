package dev.zanlorensi.auth_redis_service.adapter.exceptions;

import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.AbstractApiException;
import org.springframework.http.HttpStatus;

public class AuthenticationFailedException extends AbstractApiException {

    public AuthenticationFailedException() {
        super(HttpStatus.UNAUTHORIZED, "Authentication failed");
    }
}
