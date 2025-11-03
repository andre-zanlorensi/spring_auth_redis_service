package dev.zanlorensi.auth_redis_service.adapter.api;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.mapper.UserMapper;
import dev.zanlorensi.auth_redis_service.adapter.service.UserService;
import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.application.usecase.CreateUserUseCase;
import dev.zanlorensi.auth_redis_service.application.usecase.UpdateUserUseCase;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.infrastructure.security.annotations.IsAdmin;
import dev.zanlorensi.auth_redis_service.infrastructure.security.annotations.IsUserAndAdmin;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;


    @GetMapping("/all")
    @IsAdmin
    ResponseEntity<List<User>> listAllUsers() {
        return ResponseEntity.ok(userService.listAllUsers());
    }

    @GetMapping("/{id}")
    @IsUserAndAdmin
    ResponseEntity<UserDTO> getUserById(@PathVariable("id") UUID id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @PutMapping("{uuid}")
    @IsAdmin
    ResponseEntity<User> updateUser(@PathVariable("uuid") UUID uuid, @RequestBody UserDTO userDTO) {
        User user = updateUserUseCase.execute(uuid, userDTO);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    @IsAdmin
    ResponseEntity<Object> deleteUser(@PathVariable("id") UUID id){
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    @IsAdmin
    ResponseEntity<UserDTO> createUser(@RequestBody @Valid UserDTO dto) {
        User user = userMapper.toEntity(dto);
        User userCreated = createUserUseCase.execute(user);
        UserDTO createdDto = userMapper.toDto(userCreated);
        return ResponseEntity.ok(createdDto);
    }

}
