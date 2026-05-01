package com.identityservice.infrastructure.persistence.jpa.repo;

import com.identityservice.infrastructure.persistence.jpa.entity.TeacherEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherJpaRepository extends JpaRepository<TeacherEntity, Long> {
  Optional<TeacherEntity> findByUuid(UUID uuid);
  Page<TeacherEntity> findAllByOrderByIdAsc(Pageable pageable);
}

