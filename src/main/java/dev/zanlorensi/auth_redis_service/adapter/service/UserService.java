package dev.zanlorensi.auth_redis_service.adapter.service;

import dev.zanlorensi.auth_redis_service.adapter.exceptions.ResourceNotFoundException;
import dev.zanlorensi.auth_redis_service.adapter.repositories.UserRepository;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<User> listAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public void deleteUser(UUID uuid) {
        try {
            if (Objects.isNull(uuid)) {
                throw new RuntimeException("User not found");
            }
            userRepository.deleteById(uuid);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException("User not found with id:" + uuid);
        } catch (Exception e) {
            throw new RuntimeException("Error deleting user: ${e.message}");
        }
    }
}