package dev.zanlorensi.auth_redis_service.adapter.mapper;

import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import dev.zanlorensi.auth_redis_service.infrastructure.config.JwtUtil;
import dev.zanlorensi.auth_redis_service.utill.UserTestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserMapperTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserMapper userMapper;

    @Test
    @DisplayName("Should map User to UserDTO")
    void toDto() {
        User user = new UserTestDataBuilder.UserBuilder().build();

        UserDTO userDTO = userMapper.toDto(user);

        assertThat(userDTO).isNotNull();
        assertThat(userDTO.getName()).isEqualTo(user.getName());
        assertThat(userDTO.getEmail()).isEqualTo(user.getEmail());
        assertThat(userDTO.getRole()).isEqualTo(user.getRole());
        assertThat(userDTO.getCpf()).isEqualTo("323.189.930-33");
    }

    @Test
    @DisplayName("Should return a UserDTO CPF is null")
    void toDTOCPFNULL() {
        User user = new UserTestDataBuilder.UserBuilder().build();
        user.setCpf(null);

        UserDTO userDTO = userMapper.toDto(user);

        assertThat(userDTO).isNotNull();
        assertThat(userDTO.getName()).isEqualTo(user.getName());
        assertThat(userDTO.getEmail()).isEqualTo(user.getEmail());
        assertThat(userDTO.getCpf()).isNull();
    }

    @Test
    @DisplayName("Should return a UserDTO CPF is blank")
    void toDTOCPBlank() {
        User user = new UserTestDataBuilder.UserBuilder().build();
        user.setCpf("");

        UserDTO userDTO = userMapper.toDto(user);

        assertThat(userDTO).isNotNull();
        assertThat(userDTO.getName()).isEqualTo(user.getName());
        assertThat(userDTO.getEmail()).isEqualTo(user.getEmail());
        assertThat(userDTO.getCpf()).isEqualTo("");
    }

    @Test
    @DisplayName("toEntity should return null when DTO is null")
    void toEntity_shouldReturnNull_whenDtoIsNull(){
        User user = userMapper.toEntity(null);
        assertThat(user).isNull();
    }

    @Test
    @DisplayName("toDto should return null when Entity is null")
    void toDto_shouldReturnNull_whenEntityIsNull(){
        UserDTO dto = userMapper.toDto(null);
        assertThat(dto).isNull();
    }


    @Test
    @DisplayName("Should map UserDTO to User")
    void toEntity() {
        UserDTO userDTO = new UserTestDataBuilder.UserDTOBuilder().build();

        User user = userMapper.toEntity(userDTO);

        assertThat(user).isNotNull();
        assertThat(user.getId()).isNull();
        assertThat(user.getName()).isEqualTo(userDTO.getName());
        assertThat(user.getEmail()).isEqualTo(userDTO.getEmail());
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getPassword()).isNotNull();
    }

    @Test
    @DisplayName("Should update an existing User from a UserDTO")
    void updateEntityFromDto_shouldUpdateFields() {
        User existingUser = new UserTestDataBuilder.UserBuilder().build();
        UserDTO updateDto = new UserTestDataBuilder.UserDTOBuilder().build();
        updateDto.setName("Updated Name");
        updateDto.setStatus(UserStatus.INACTIVE);
        updateDto.setPassword("newPassword123");

        userMapper.updateEntityFromDto(updateDto, existingUser);

        assertThat(existingUser.getName()).isEqualTo("Updated Name");
        assertThat(existingUser.getStatus()).isEqualTo(UserStatus.INACTIVE);
        assertThat(existingUser.getId()).isNotNull();
        assertThat(existingUser.getCpf()).isEqualTo("32318993033");
        assertThat(passwordEncoder.matches(updateDto.getPassword(), existingUser.getPassword())).isTrue();
    }

    @Test
    @DisplayName("updateEntityFromDto should do nothing when DTO is null")
    void updateEntityFromDto_shouldDoNothing_whenDtoIsNull(){
        User user = new UserTestDataBuilder.UserBuilder().build();
        String originalName = user.getName();

        userMapper.updateEntityFromDto(null, user);

        assertThat(user.getName()).isEqualTo(originalName);
    }

    @Test
    @DisplayName("updateEntity should not encode password when password is null")
    void updateEntityFromDto_shouldNotEncodePassword_whenPasswordIsNull(){
        User existingUser = new UserTestDataBuilder.UserBuilder().build();
        UserDTO updateDto = new UserTestDataBuilder.UserDTOBuilder().build();
        updateDto.setPassword(null);

        userMapper.updateEntityFromDto(updateDto, existingUser);

        assertThat(existingUser.getPassword()).isEqualTo("password");
    }

    @Test
    @DisplayName("updateEntity should not encode password when password is black")
    void updateEntityFromDto_shouldNotEncodePassword_whenPasswordIsBlank(){
        User existingUser = new UserTestDataBuilder.UserBuilder().build();
        UserDTO updateDto = new UserTestDataBuilder.UserDTOBuilder().build();
        updateDto.setPassword("");

        userMapper.updateEntityFromDto(updateDto, existingUser);

        assertThat(existingUser.getPassword()).isEqualTo("password");
    }



}