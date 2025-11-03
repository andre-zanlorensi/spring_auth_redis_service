package dev.zanlorensi.auth_redis_service.infrastructure.config;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.repositories.TokenRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationProcessor {

    private final JwtUtil jwtUtil;
    private final TokenRepository tokenRepository;


    public boolean authenticate (String jwt, HttpServletRequest request){
        try{
            if(!jwtUtil.validateToken(jwt)){
                log.warn("Invalid JWT token provided");
                return false;
            }

            String entityUUID = jwtUtil.extractUUID(jwt);
            TokenEntity tokenEntity = getTokenEntityByUUID(UUID.fromString(entityUUID));

            String role = tokenEntity.getRole().toString();
            setAuthentication(entityUUID,role,request);
            return true;
        }catch (Exception e ){
            log.error("Error during JWT authentication: {}", e.getMessage());
            return false;
        }
    }

    private TokenEntity getTokenEntityByUUID(UUID uuid) {
        return tokenRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found with UUID: " + uuid));
    }

    private void setAuthentication(String entityUUID, String role, HttpServletRequest request) {
        var authorities = Collections.singletonList( new SimpleGrantedAuthority(role) );
        var authentication = new UsernamePasswordAuthenticationToken(
                entityUUID,
                null,
                authorities
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
