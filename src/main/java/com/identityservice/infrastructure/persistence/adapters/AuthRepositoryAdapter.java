package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.ports.AuthRepository;
import com.identityservice.infrastructure.persistence.jpa.repo.UserJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class AuthRepositoryAdapter implements AuthRepository {
  private final UserJpaRepository users;

  public AuthRepositoryAdapter(UserJpaRepository users) {
    this.users = users;
  }

  @Override
  public Optional<UserForLogin> findUserForLoginByEmail(String email) {
    return users.findOneWithRolesByEmail(email).map(u -> new UserForLogin(
        u.getUuid().toString(),
        u.getEmail(),
        u.getPassword(),
        u.getRoles().stream().map(ur -> ur.getRole().getName()).toList(),
        u.getCompanyId()
    ));
  }
}

