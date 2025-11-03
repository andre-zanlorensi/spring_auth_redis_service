package dev.zanlorensi.auth_redis_service.application.usecase;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.mapper.UserMapper;
import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateUserUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public User execute(UUID uuid, UserDTO userDTO){
        try{
            User userFound = userRepository.findById(uuid).orElseThrow(
                    () -> new ResourceNotFoundException("User not found with id:" + uuid));
            userMapper.updateEntityFromDto(userDTO, userFound);
            return userRepository.save(userFound);
        }catch (Exception e){
            throw new RuntimeException("Error updating user: ${e.message}");
        }
    }
}
