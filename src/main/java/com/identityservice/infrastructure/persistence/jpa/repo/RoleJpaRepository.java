package com.identityservice.infrastructure.persistence.jpa.repo;

import com.identityservice.infrastructure.persistence.jpa.entity.RoleEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleJpaRepository extends JpaRepository<RoleEntity, Long> {
  Optional<RoleEntity> findByUuid(UUID uuid);
  Optional<RoleEntity> findByName(String name);
  Page<RoleEntity> findAllByOrderByIdAsc(Pageable pageable);
}

