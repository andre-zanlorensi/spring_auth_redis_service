package dev.zanlorensi.auth_redis_service.adapter.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.zanlorensi.auth_redis_service.adapter.service.UserAuthService;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Optional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RedisControllerTest {

    @Mock
    private UserAuthService userAuthService;

    @InjectMocks
    private RedisController redisController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        validatorFactoryBean.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(redisController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validatorFactoryBean)
                .build();
    }

    @Test
    @DisplayName("GET / Should return an entity from Redis")
    void teste_get() throws Exception {
        UUID uuid = UUID.randomUUID();
        TokenEntity tokenEntity = TokenEntity.builder()
                .id(uuid)
                .cpf("32318993033")
                .email("teste@teste.com")
                .realm("Realm")
                .role(Role.ROLE_ADMIN)
                .expiration(123L)
                .name("name")
                .password("password")
                .userId(UUID.randomUUID())
                .status(UserStatus.ACTIVE)
                .build();

        Mockito.when(userAuthService.getEntityFromRedis(uuid)).thenReturn(Optional.of(tokenEntity));
        mockMvc.perform(get("/redis/token/{uuid}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(uuid.toString()))
                .andExpect(jsonPath("$.cpf").value("32318993033"));
        Mockito.verify(userAuthService, Mockito.times(1)).getEntityFromRedis(uuid);
    }

    @Test
    @DisplayName("Must return ReponseEntitny when not found")
    void returnNOtFound() throws Exception {
        UUID uuid = UUID.randomUUID();
        Mockito.when(userAuthService.getEntityFromRedis(uuid)).thenReturn(Optional.empty());
        mockMvc.perform(get("/redis/token/{uuid}", uuid))
                .andExpect(status().isNotFound());
        Mockito.verify(userAuthService, Mockito.times(1)).getEntityFromRedis(uuid);
    }
}