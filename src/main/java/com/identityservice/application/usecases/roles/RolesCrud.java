package com.identityservice.application.usecases.roles;

import com.identityservice.application.errors.NotFoundError;
import com.identityservice.domain.model.Role;
import com.identityservice.domain.ports.RoleRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RolesCrud {
  private final RoleRepository roles;

  public RolesCrud(RoleRepository roles) {
    this.roles = roles;
  }

  public Role create(String name, String description) {
    return roles.create(name, description);
  }

  public List<Role> findAll(Integer skip, Integer take) {
    return roles.findAll(skip, take);
  }

  public Role findByUuid(String uuid) {
    return roles.findByUuid(uuid).orElseThrow(() -> new NotFoundError("Role not found"));
  }

  public Role updateByUuid(String uuid, String name, String description) {
    // keep same behavior as prisma update: throw if missing
    findByUuid(uuid);
    return roles.updateByUuid(uuid, name, description);
  }

  public Role deleteByUuid(String uuid) {
    findByUuid(uuid);
    return roles.deleteByUuid(uuid);
  }
}

