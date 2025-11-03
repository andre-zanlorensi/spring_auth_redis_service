package dev.zanlorensi.auth_redis_service.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserAuthRequest(
        @NotNull
        @Email
        @Email
        String email,
        @NotNull
        @NotBlank
        String password
) {
    public UserAuthRequest {
        if (!email.contains(".")) {
            throw new IllegalArgumentException("The email must include a valid domain. Ex: @gmail.com.");
        }
    }
}
