package com.identityservice.application.usecases.users;

import com.identityservice.application.errors.NotFoundError;
import com.identityservice.domain.model.User;
import com.identityservice.domain.ports.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UsersCrud {
  private final UserRepository users;

  public UsersCrud(UserRepository users) {
    this.users = users;
  }

  public List<User> findAll(Integer skip, Integer take) {
    return users.findAll(skip, take);
  }

  public User findByUuid(String uuid) {
    return users.findByUuid(uuid).orElseThrow(() -> new NotFoundError("User not found"));
  }

  public User updateByUuid(String uuid, UserRepository.UpdateInput input) {
    findByUuid(uuid);
    return users.updateByUuid(uuid, input);
  }

  public User deleteByUuid(String uuid) {
    findByUuid(uuid);
    return users.deleteByUuid(uuid);
  }
}

