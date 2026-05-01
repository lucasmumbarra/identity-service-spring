package com.identityservice.domain.ports;

import com.identityservice.domain.model.Role;
import java.util.List;
import java.util.Optional;

public interface RoleRepository {
  Role create(String name, String description);

  List<Role> findAll(Integer skip, Integer take);

  Optional<Role> findByUuid(String uuid);

  Optional<Role> findByName(String name);

  Role updateByUuid(String uuid, String name, String description);

  Role deleteByUuid(String uuid);
}

