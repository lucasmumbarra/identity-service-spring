package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.ports.UserRoleRepository;
import com.identityservice.infrastructure.persistence.jpa.entity.UserRoleEntity;
import com.identityservice.infrastructure.persistence.jpa.repo.RoleJpaRepository;
import com.identityservice.infrastructure.persistence.jpa.repo.UserJpaRepository;
import com.identityservice.infrastructure.persistence.jpa.repo.UserRoleJpaRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class UserRoleRepositoryAdapter implements UserRoleRepository {
  private final UserRoleJpaRepository repo;
  private final UserJpaRepository users;
  private final RoleJpaRepository roles;

  public UserRoleRepositoryAdapter(UserRoleJpaRepository repo, UserJpaRepository users, RoleJpaRepository roles) {
    this.repo = repo;
    this.users = users;
    this.roles = roles;
  }

  @Override
  public void create(String userUuid, String roleUuid) {
    var user = users.findByUuid(UUID.fromString(userUuid)).orElseThrow();
    var role = roles.findByUuid(UUID.fromString(roleUuid)).orElseThrow();
    UserRoleEntity e = new UserRoleEntity();
    e.setUser(user);
    e.setRole(role);
    repo.save(e);
  }
}

