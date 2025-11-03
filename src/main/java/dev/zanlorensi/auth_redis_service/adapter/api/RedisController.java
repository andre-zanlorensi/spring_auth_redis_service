package dev.zanlorensi.auth_redis_service.adapter.api;

import dev.zanlorensi.auth_redis_service.adapter.service.UserAuthService;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.infrastructure.security.annotations.IsAdmin;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/redis")
@RequiredArgsConstructor
public class RedisController {

    private final UserAuthService userAuthService;

    @GetMapping("/token/{uuid}")
    @IsAdmin
    ResponseEntity<?> getEntityFromRedis(@PathVariable UUID uuid){
        Optional<TokenEntity> entity = userAuthService.getEntityFromRedis(uuid);
        if(entity.isPresent()){
            return ResponseEntity.ok(entity.get());
        }
        return ResponseEntity.notFound().build();
    }
}
