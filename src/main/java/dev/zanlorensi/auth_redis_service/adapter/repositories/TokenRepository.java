package dev.zanlorensi.auth_redis_service.adapter.repositories;

import dev.zanlorensi.auth_redis_service.domain.entities.TokenEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TokenRepository extends CrudRepository<TokenEntity, UUID> {
}