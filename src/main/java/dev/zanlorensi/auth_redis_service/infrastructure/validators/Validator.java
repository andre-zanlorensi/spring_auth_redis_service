package dev.zanlorensi.auth_redis_service.infrastructure.validators;

public interface Validator<T> {
    void validate(T object);
}