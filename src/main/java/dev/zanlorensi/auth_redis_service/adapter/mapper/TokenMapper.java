package dev.zanlorensi.auth_redis_service.adapter.mapper;


import dev.zanlorensi.auth_redis_service.application.dto.TokenDTO;
import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import dev.zanlorensi.auth_redis_service.domain.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class TokenMapper {

    @Mapping(target = "expiration", source = "expiration")
    public abstract TokenEntity toEntity(TokenDTO dto);

    public abstract TokenDTO toDtoFromUser(User user);

    public abstract TokenDTO toDtoFromEntity(TokenEntity entity);
}
