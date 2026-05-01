package com.identityservice.application.usecases.users;

import com.identityservice.application.errors.BadRequestError;
import com.identityservice.application.errors.UnauthorizedError;
import com.identityservice.domain.model.Role;
import com.identityservice.domain.model.User;
import com.identityservice.domain.ports.RoleRepository;
import com.identityservice.domain.ports.TeacherRepository;
import com.identityservice.domain.ports.TransactionRunner;
import com.identityservice.domain.ports.UserRepository;
import com.identityservice.domain.ports.UserRoleRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CreateTeacherUserUseCase {
  private final TransactionRunner tx;
  private final RoleRepository roles;
  private final UserRepository users;
  private final UserRoleRepository userRoles;
  private final TeacherRepository teachers;

  public CreateTeacherUserUseCase(
      TransactionRunner tx,
      RoleRepository roles,
      UserRepository users,
      UserRoleRepository userRoles,
      TeacherRepository teachers
  ) {
    this.tx = tx;
    this.roles = roles;
    this.users = users;
    this.userRoles = userRoles;
    this.teachers = teachers;
  }

  public User execute(Input input, ActorContext actor) {
    boolean allowed = actor.roles().contains("SUPER_ADMIN") || actor.roles().contains("ADMIN") || actor.roles().contains("SECRETARY");
    if (!allowed) throw new UnauthorizedError("Not allowed to create TEACHER users");

    Role role = roles.findByName("TEACHER").orElseThrow(() -> new BadRequestError("TEACHER role not found (seed required)"));
    if (input.companyId() == null || input.companyId().trim().isBlank()) throw new BadRequestError("companyId is required for TEACHER");

    return tx.run(() -> {
      User user = users.create(new UserRepository.CreateInput(
          input.companyId().trim(),
          input.firstName(),
          input.lastName(),
          input.email(),
          input.password(),
          input.personRegistrationNumber()
      ));
      userRoles.create(user.uuid(), role.uuid());
      teachers.create(user.uuid(), "not defined");
      return user;
    });
  }

  public record Input(
      String companyId,
      String firstName,
      String lastName,
      String email,
      String password,
      String personRegistrationNumber
  ) {}

  public record ActorContext(List<String> roles) {}
}

