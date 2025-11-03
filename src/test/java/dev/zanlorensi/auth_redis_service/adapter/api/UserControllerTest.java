package dev.zanlorensi.auth_redis_service.adapter.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.mapper.UserMapper;
import dev.zanlorensi.auth_redis_service.adapter.service.UserService;
import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.application.usecase.CreateUserUseCase;
import dev.zanlorensi.auth_redis_service.application.usecase.UpdateUserUseCase;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import dev.zanlorensi.auth_redis_service.infrastructure.exceptions.GlobalExceptionHandler;
import net.bytebuddy.asm.Advice;
import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private CreateUserUseCase createUserUseCase;

    @Mock
    private UpdateUserUseCase updateUserUseCase;

    @Mock
    private MockMvc mockMvc;

    @InjectMocks
    private UserController userController;

    private UUID uuid;
    private User user;
    private UserDTO userDTO;

    @BeforeEach
    void setup() {
        LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
        localValidatorFactoryBean.afterPropertiesSet();

        this.uuid = UUID.randomUUID();
        this.user = User.builder()
                .id(uuid)
                .name("name")
                .email("teste@tes.com")
                .realm("teste")
                .password("password")
                .role(Role.ROLE_ADMIN)
                .cpf("32318993033")
                .status(UserStatus.ACTIVE)
                .build();
        this.userDTO = new UserDTO("name",
                "password",
                "teste@gmail.com",
                Role.ROLE_ADMIN,
                "32318993033",
                UserStatus.ACTIVE,
                "teste");

        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(localValidatorFactoryBean)
                .build();
    }

    @Test
    @DisplayName("Should return a list of users")
    void listAllUsers() throws Exception {
        User user2 = new User();
        List<User> users = List.of(user, user2);

        Mockito.when(userService.listAllUsers()).thenReturn(users);

        mockMvc.perform(get("/user/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        Mockito.verify(userService).listAllUsers();
    }

    @Test
    @DisplayName("Should return an User when id is valid")
    void getUserById() throws Exception {
        Mockito.when(userService.findById(uuid)).thenReturn(Optional.of(user));
        Mockito.when(userMapper.toDto(user)).thenReturn(userDTO);

        mockMvc.perform(get("/user/{id}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(userDTO.getName()));
        Mockito.verify(userMapper).toDto(user);
        Mockito.verify(userService).findById(uuid);
    }

    @Test
    @DisplayName("Should thrown an exception when user not found")
    void returnNotFoundWhenUserNotFound() throws Exception {
        Mockito.when(userService.findById(uuid)).thenReturn(Optional.empty());
        mockMvc.perform(get("/user/{id}", uuid))
                .andExpect(status().isNotFound());
        Mockito.verify(userService).findById(uuid);
    }

    @Test
    @DisplayName("Should update an user")
    void updateUser() throws Exception {
        Mockito.when(updateUserUseCase.execute(Mockito.eq(uuid), any(UserDTO.class))).thenReturn(user);

        mockMvc.perform(put("/user/{uuid}", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(user.getName()));

        Mockito.verify(updateUserUseCase).execute(Mockito.eq(uuid), any(UserDTO.class));
    }

    @Test
    @DisplayName("Should delete a user")
    void deleteUser() throws Exception {
        doNothing().when(userService).deleteUser(uuid);

        mockMvc.perform(delete("/user/{uuid}", uuid))
                .andExpect(status().isNoContent());

        Mockito.verify(userService).deleteUser(uuid);
    }

    @Test
    @DisplayName("Should create an User")
    void createUser() throws Exception {
        Mockito.when(userMapper.toEntity(Mockito.any(UserDTO.class))).thenReturn(user);
        Mockito.when(createUserUseCase.execute(user)).thenReturn(user);
        Mockito.when(userMapper.toDto(user)).thenReturn(userDTO);

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(userDTO.getName()));
        Mockito.verify(userMapper).toEntity(Mockito.any(UserDTO.class));
        Mockito.verify(createUserUseCase).execute(user);
        Mockito.verify(userMapper).toDto(user);

    }
}