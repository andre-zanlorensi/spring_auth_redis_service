package dev.zanlorensi.auth_redis_service.adapter.api;

import dev.zanlorensi.auth_redis_service.adapter.service.UserAuthService;
import dev.zanlorensi.auth_redis_service.application.dto.LoginResponse;
import dev.zanlorensi.auth_redis_service.application.dto.RefreshTokenRequest;
import dev.zanlorensi.auth_redis_service.application.dto.UserAuthRequest;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserAuthService userAuthService;

    @PostMapping("/login")
    @PermitAll
    ResponseEntity<LoginResponse> login(@RequestBody @Valid UserAuthRequest request) {
        LoginResponse reponse = userAuthService.login(request);
        return ResponseEntity.ok(reponse);
    }

    @PostMapping("/refresh")
    @PermitAll
    ResponseEntity<LoginResponse> refreshToken (@Valid @RequestBody RefreshTokenRequest request ){
        LoginResponse response = userAuthService.refreshToken(request.refreshToken());
        return ResponseEntity.ok(response);
    }

}
