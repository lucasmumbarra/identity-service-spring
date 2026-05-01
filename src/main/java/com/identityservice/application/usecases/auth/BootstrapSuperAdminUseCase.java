package com.identityservice.application.usecases.auth;

import com.identityservice.application.errors.BadRequestError;
import com.identityservice.domain.model.Role;
import com.identityservice.domain.model.User;
import com.identityservice.domain.ports.RoleRepository;
import com.identityservice.domain.ports.SuperAdminQuery;
import com.identityservice.domain.ports.TransactionRunner;
import com.identityservice.domain.ports.UserRepository;
import com.identityservice.domain.ports.UserRoleRepository;
import org.springframework.stereotype.Service;

@Service
public class BootstrapSuperAdminUseCase {
  private final TransactionRunner tx;
  private final RoleRepository rolesRepo;
  private final UserRepository usersRepo;
  private final UserRoleRepository userRolesRepo;
  private final SuperAdminQuery hasSuperAdmin;

  public BootstrapSuperAdminUseCase(
      TransactionRunner tx,
      RoleRepository rolesRepo,
      UserRepository usersRepo,
      UserRoleRepository userRolesRepo,
      SuperAdminQuery hasSuperAdmin
  ) {
    this.tx = tx;
    this.rolesRepo = rolesRepo;
    this.usersRepo = usersRepo;
    this.userRolesRepo = userRolesRepo;
    this.hasSuperAdmin = hasSuperAdmin;
  }

  public User execute(String firstName, String lastName, String email, String password) {
    if (hasSuperAdmin.exists()) throw new BadRequestError("SUPER_ADMIN already exists");

    Role superRole = rolesRepo.findByName("SUPER_ADMIN")
        .orElseThrow(() -> new BadRequestError("SUPER_ADMIN role not found (seed required)"));

    return tx.run(() -> {
      User user = usersRepo.create(new UserRepository.CreateInput(
          null,
          firstName,
          lastName,
          email,
          password,
          null
      ));

      userRolesRepo.create(user.uuid(), superRole.uuid());
      return user;
    });
  }
}

