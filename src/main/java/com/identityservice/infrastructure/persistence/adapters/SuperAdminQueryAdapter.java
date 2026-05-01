package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.ports.SuperAdminQuery;
import com.identityservice.infrastructure.persistence.jpa.repo.UserRoleJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class SuperAdminQueryAdapter implements SuperAdminQuery {
  private final UserRoleJpaRepository repo;

  public SuperAdminQueryAdapter(UserRoleJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public boolean exists() {
    return repo.existsSuperAdmin();
  }
}

