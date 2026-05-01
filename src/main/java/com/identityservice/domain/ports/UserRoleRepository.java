package com.identityservice.domain.ports;

public interface UserRoleRepository {
  void create(String userUuid, String roleUuid);
}

