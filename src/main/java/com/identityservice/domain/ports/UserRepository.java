package com.identityservice.domain.ports;

import com.identityservice.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
  record CreateInput(
      String companyId,
      String firstName,
      String lastName,
      String email,
      String password,
      String personRegistrationNumber
  ) {}

  record UpdateInput(
      String companyId,
      String firstName,
      String lastName,
      String email,
      String password,
      String personRegistrationNumber
  ) {}

  User create(CreateInput input);

  List<User> findAll(Integer skip, Integer take);

  Optional<User> findByUuid(String uuid);

  User updateByUuid(String uuid, UpdateInput input);

  User deleteByUuid(String uuid);
}

