package dev.zanlorensi.auth_redis_service.adapter.service;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("findByEmail id Should return user ")
    void findByEmail(){
        String email= "teste@teste.com.br";
        User user = new User();
        user.setEmail(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        Optional<User> userFound = userService.findByEmail(email);
        assertTrue(userFound.isPresent());
        assertEquals(email, userFound.get().getEmail());
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("List all Users")
    void listUsers(){
        User user1 = new User();
        User user2 = new User();
        List<User> userList = List.of(user1,user2);
        when(userRepository.findAll()).thenReturn(userList);
        List<User> users = userService.listAllUsers();
        assertEquals(userList,users);
        assertFalse(users.isEmpty());
        assertEquals(2, users.size());
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("find by Id")
    void findById(){
        UUID uuid = UUID.randomUUID();
        User user = new User();
        user.setId(uuid);
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.of(user));
        Optional<User> userFound = userService.findById(uuid);
        assertEquals(user,userFound.get());
        assertTrue(userFound.isPresent());
        assertEquals(uuid, userFound.get().getId());
        verify(userRepository).findById(uuid);
    }

    @Test
    @DisplayName("Should call repository and delete User")
    void deleteUser(){
        UUID uuid = UUID.randomUUID();
        User user = new User();
        user.setId(uuid);

        doNothing().when(userRepository).deleteById(uuid);
        userService.deleteUser(uuid);
        assertDoesNotThrow(() -> userService.deleteUser(uuid));
        verify(userRepository,times(2)).deleteById(uuid);
    }

    @Test
    @DisplayName("Should return Runtime Exception")
    void returnRuntimeException(){
        assertThrows(RuntimeException.class, () -> userService.deleteUser(null));
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should return ResourceNotFoundException")
    void returnResourceNotFoundException(){
        UUID uuid = UUID.randomUUID();
        doThrow(new EmptyResultDataAccessException(1)).when(userRepository).deleteById(uuid);
        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(uuid) );
    }
}