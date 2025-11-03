package dev.zanlorensi.auth_redis_service.adapter.exceptions;

import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.AbstractApiException;
import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends AbstractApiException {
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
