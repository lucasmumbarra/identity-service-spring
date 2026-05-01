package com.identityservice.infrastructure.persistence.jpa.repo;

import com.identityservice.infrastructure.persistence.jpa.entity.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
  Optional<UserEntity> findByUuid(UUID uuid);
  Optional<UserEntity> findByEmail(String email);
  Page<UserEntity> findAllByOrderByIdAsc(Pageable pageable);

  @EntityGraph(attributePaths = {"roles", "roles.role"})
  Optional<UserEntity> findOneWithRolesByEmail(String email);
}

