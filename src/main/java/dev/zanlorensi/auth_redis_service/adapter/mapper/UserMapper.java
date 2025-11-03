package dev.zanlorensi.auth_redis_service.adapter.mapper;

import dev.zanlorensi.auth_redis_service.application.dto.UserDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

@Mapper(componentModel = "spring", imports = {UserStatus.class})
public abstract class UserMapper {

    @Autowired
    protected PasswordEncoder passwordEncoder;

    public abstract UserDTO toDto(User entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", expression = "java(UserStatus.ACTIVE)")
    public abstract User toEntity(UserDTO dto);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cpf", ignore = true)
    public abstract void updateEntityFromDto(UserDTO dto, @MappingTarget User entity);

    @AfterMapping
    protected void updateValuesEntity(UserDTO dto, @MappingTarget User user) {
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
    }

    @AfterMapping
    protected void updateValuesDto(User entity, @MappingTarget UserDTO dto) {
        if (entity.getCpf() != null && !entity.getCpf().isBlank()) {
            dto.setCpf(entity.getCpf().replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4"));
        }
    }
}
