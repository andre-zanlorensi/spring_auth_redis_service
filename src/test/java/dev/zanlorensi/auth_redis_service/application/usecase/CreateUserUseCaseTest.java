package dev.zanlorensi.auth_redis_service.application.usecase;

import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.infrastructure.validators.Validator;
import dev.zanlorensi.auth_redis_service.utill.UserTestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CreateUserUseCaseTest {

    @Mock
    UserRepository repository;

    @Mock
    List<Validator<User>> validators;

    @InjectMocks
    CreateUserUseCase useCase;

    @Test
    @DisplayName("Execute creation of user and remove especial characters from cpf")
    void executeCreation(){
        User user = new UserTestDataBuilder.UserBuilder().build();
        user.setCpf("323.189.930-33");
       Mockito.doNothing().when(validators).forEach(Mockito.any());
        Mockito.when(repository.save(user)).thenReturn(user);

        useCase.execute(user);

        assertEquals("32318993033", user.getCpf());
    }

    @Test
    @DisplayName("Execute creation of user and remove especial characters from cpf")
    void executeCreationAndDoestRemoveSpecialCharacters(){
        User user = new UserTestDataBuilder.UserBuilder().build();
        user.setCpf(null);

        User user2 = new UserTestDataBuilder.UserBuilder().build();
        user2.setCpf("");

        Mockito.doNothing().when(validators).forEach(Mockito.any());
        Mockito.when(repository.save(user)).thenReturn(user);

        useCase.execute(user);
        useCase.execute(user2);

        assertNull(user.getCpf());
        assertEquals("",user2.getCpf());
    }


}