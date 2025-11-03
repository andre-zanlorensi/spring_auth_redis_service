package dev.zanlorensi.auth_redis_service.utill;

import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;

import java.util.UUID;

public class UserTestDataBuilder {
    public static class UserDTOBuilder {
        private final UserDTO userDTO = new UserDTO();

        public UserDTOBuilder(){
            userDTO.setName("test");
            userDTO.setPassword("password");
            userDTO.setEmail("email@email.com");
            userDTO.setRole(Role.ROLE_ADMIN);
            userDTO.setCpf("32318993033");
            userDTO.setStatus(UserStatus.ACTIVE);
            userDTO.setRealm("realm");
        }
        public UserDTO build(){
            return userDTO;
        }

    }

    public static class UserBuilder {
        private final User.UserBuilder userBuilder = User.builder();

        public UserBuilder(){
            userBuilder.id(UUID.randomUUID());
            userBuilder.name("test");
            userBuilder.password("password");
            userBuilder.email("email@email.com");
            userBuilder.cpf("32318993033");
            userBuilder.role(Role.ROLE_ADMIN);
            userBuilder.status(UserStatus.ACTIVE);
            userBuilder.realm("realm");
        }
        public User build(){
            return userBuilder.build();
        }
    }
}

