package dev.zanlorensi.auth_redis_service.infrastructure.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtRequestFilterTest {

    @Mock
    private JwtAuthenticationProcessor jwtAuthenticationProcessor;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtRequestFilter jwtRequestFilter;

    @Test
    void doFilterInternal_shouldSkipFilterForAuthEndpoint() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/auth/login");
        when(request.getServletPath()).thenReturn("/auth/login");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, jwtAuthenticationProcessor);
    }

    @Test
    void doFilterInternal_shouldSkipFilterWhenNoAuthorizationHeader() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, jwtAuthenticationProcessor);
    }

    @Test
    void doFilterInternal_shouldSkipFilterWhenAuthorizationHeaderNotBearer() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn("Basic dXNlcjpwYXNzd29yZA==");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, jwtAuthenticationProcessor);
    }

    @Test
    void doFilterInternal_shouldProcessTokenAndAuthenticate() throws ServletException, IOException {
        String token = "valid.token.here";
        String authHeader = "Bearer " + token;

        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn(authHeader);
        when(jwtUtil.extractJwtFromHeader(authHeader)).thenReturn(token);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil).extractJwtFromHeader(authHeader);
        verify(jwtAuthenticationProcessor).authenticate(token, request);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_shouldHandleExpiredJwtException() throws ServletException, IOException {
        String token = "expired.token.here";
        String authHeader = "Bearer " + token;

        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn(authHeader);
        when(jwtUtil.extractJwtFromHeader(authHeader)).thenReturn(token);
        doThrow(new ExpiredJwtException(null, null, "Expired")).when(jwtAuthenticationProcessor).authenticate(token, request);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expired");
        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void doFilterInternal_shouldHandleSignatureException() throws ServletException, IOException {
        String token = "invalid.signature.token";
        String authHeader = "Bearer " + token;

        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn(authHeader);
        when(jwtUtil.extractJwtFromHeader(authHeader)).thenReturn(token);
        doThrow(new SignatureException("Invalid Signature")).when(jwtAuthenticationProcessor).authenticate(token, request);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void doFilterInternal_shouldHandleMalformedJwtException() throws ServletException, IOException {
        String token = "malformed.token";
        String authHeader = "Bearer " + token;

        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn(authHeader);
        when(jwtUtil.extractJwtFromHeader(authHeader)).thenReturn(token);
        doThrow(new MalformedJwtException("Malformed Token")).when(jwtAuthenticationProcessor).authenticate(token, request);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
        verifyNoMoreInteractions(filterChain);
    }

    @Test
    void doFilterInternal_shouldHandleGenericExceptionAndContinueChain() throws ServletException, IOException {
        String token = "some.token";
        String authHeader = "Bearer " + token;

        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getServletPath()).thenReturn("/api/test");
        when(request.getHeader("Authorization")).thenReturn(authHeader);
        when(jwtUtil.extractJwtFromHeader(authHeader)).thenReturn(token);
        doThrow(new RuntimeException("Some other error")).when(jwtAuthenticationProcessor).authenticate(token, request);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }
}