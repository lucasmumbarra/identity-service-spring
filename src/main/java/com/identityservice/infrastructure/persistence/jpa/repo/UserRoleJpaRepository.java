package com.identityservice.infrastructure.persistence.jpa.repo;

import com.identityservice.infrastructure.persistence.jpa.entity.UserRoleEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleJpaRepository extends JpaRepository<UserRoleEntity, Long> {
  @Query("select (count(ur) > 0) from UserRoleEntity ur where ur.role.name = 'SUPER_ADMIN'")
  boolean existsSuperAdmin();
}

