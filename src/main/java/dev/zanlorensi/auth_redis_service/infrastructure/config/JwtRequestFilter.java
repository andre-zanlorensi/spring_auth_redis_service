package dev.zanlorensi.auth_redis_service.infrastructure.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtAuthenticationProcessor jwtAuthenticationProcessor;
    private final JwtUtil jwtUtil;


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        logRequestPaths(request);

        if (shouldSkipJwtValidation(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        final String authorizationHeader = request.getHeader("Authorization");
        if (!isBearerTokenPresent(authorizationHeader)) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            String jwt = jwtUtil.extractJwtFromHeader(authorizationHeader);
            jwtAuthenticationProcessor.authenticate(jwt, request);
        } catch (ExpiredJwtException e) {
            log.warn("JWT token expired: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expired");
            return;
        } catch (SignatureException | MalformedJwtException e) {
            log.warn("Invalid JWT signature or format: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    private void logRequestPaths(HttpServletRequest request) {
        String requestPath = request.getRequestURI();
        String servletPath = request.getServletPath();
        log.info("Request URI: {}", requestPath);
        log.info("Servlet Path: {}", servletPath);
    }

    private boolean shouldSkipJwtValidation(HttpServletRequest request) {
        String requestPath = request.getRequestURI();
        String servletPath = request.getServletPath();
        if (requestPath.startsWith("/auth/") || servletPath.startsWith("/auth/")) {
            log.info("Skipping JWT validation for auth endpoint");
            return true;
        }
        return false;
    }

    private boolean isBearerTokenPresent(String authorizationHeader) {
        return authorizationHeader != null && authorizationHeader.startsWith("Bearer ");
    }

}