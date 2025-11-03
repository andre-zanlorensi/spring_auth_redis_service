package dev.zanlorensi.auth_redis_service.application.usecase;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.mapper.UserMapper;
import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.utill.UserTestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UpdateUserUseCaseTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    UpdateUserUseCase updateUserUseCase;

    @Test
    @DisplayName("Should return an update User")
    void execute() {
        User user = new UserTestDataBuilder.UserBuilder().build();
        UserDTO userDTO = new UserTestDataBuilder.UserDTOBuilder().build();
        userDTO.setName("new name");

        Mockito.when(repository.findById(user.getId())).thenReturn(Optional.of(user));
        Mockito.when(repository.save(user)).thenReturn(user);

        Mockito.doAnswer((InvocationOnMock invocation) -> {
            User userEntity = invocation.getArgument(1);
            userEntity.setName(userDTO.getName());
            return null;
        }).when(userMapper).updateEntityFromDto(userDTO, user);

        User updatedUser = updateUserUseCase.execute(user.getId(), userDTO);

        assertNotNull(updatedUser);
        assertEquals("new name", updatedUser.getName());
        Mockito.verify(repository).findById(user.getId());
        Mockito.verify(userMapper).updateEntityFromDto(userDTO, user);
        Mockito.verify(repository).save(user);
    }


    @Test
    @DisplayName("Must return an Exception whe User is not Found")
    void returnExceptionWhenUserIsNotFound(){
        User user = new UserTestDataBuilder.UserBuilder().build();
        UserDTO userDTO = new UserTestDataBuilder.UserDTOBuilder().build();
        Mockito.when(repository.findById(user.getId())).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> updateUserUseCase.execute(user.getId(), userDTO));

        assertEquals("Error updating user: ${e.message}", exception.getMessage());
        Mockito.verify(repository).findById(user.getId());
    }
}