package dev.zanlorensi.auth_redis_service.adapter.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.zanlorensi.auth_redis_service.adapter.service.UserAuthService;
import dev.zanlorensi.auth_redis_service.application.dto.LoginResponse;
import dev.zanlorensi.auth_redis_service.application.dto.RefreshTokenRequest;
import dev.zanlorensi.auth_redis_service.application.dto.UserAuthRequest;
import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserAuthService userAuthService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST /login - Should return Login when credentials are ok")
    void login_shouldReturnOk_whenCredentialsAreValid() throws Exception {
        UserAuthRequest request = new UserAuthRequest("teste@teste.com","1234");
        LoginResponse loginResponse = new LoginResponse("accessToken", "refreshToken");

        when(userAuthService.login(any(UserAuthRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("accessToken"))
                .andExpect(jsonPath("$.refreshToken").value("refreshToken"));
    }

    @Test
    @DisplayName("POST /login - Should return Bad Request when request is invalid")
    void login_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        UserAuthRequest request = new UserAuthRequest("teste@gmail.com", "");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /refresh - Should return new Login when refresh token is valid")
    void refreshToken_shouldReturnOk_whenRefreshTokenIsValid() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest("validRefreshToken");
        LoginResponse loginResponse = new LoginResponse("newAccessToken", "newRefreshToken");

        when(userAuthService.refreshToken(any(String.class))).thenReturn(loginResponse);

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("newAccessToken"))
                .andExpect(jsonPath("$.refreshToken").value("newRefreshToken"));
    }

    @Test
    @DisplayName("POST /refresh - Should return Bad Request when request is invalid")
    void refreshToken_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest("");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


}