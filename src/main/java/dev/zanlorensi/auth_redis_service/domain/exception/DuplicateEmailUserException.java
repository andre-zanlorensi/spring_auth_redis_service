package dev.zanlorensi.auth_redis_service.domain.exception;

import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.AbstractApiException;
import org.springframework.http.HttpStatus;

public class DuplicateEmailUserException extends AbstractApiException {
    public DuplicateEmailUserException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
