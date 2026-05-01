package com.identityservice.application.usecases.users;

import com.identityservice.application.errors.BadRequestError;
import com.identityservice.application.errors.UnauthorizedError;
import com.identityservice.domain.model.Role;
import com.identityservice.domain.model.User;
import com.identityservice.domain.ports.RoleRepository;
import com.identityservice.domain.ports.TransactionRunner;
import com.identityservice.domain.ports.UserRepository;
import com.identityservice.domain.ports.UserRoleRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CreateUserWithRoleUseCase {
  private static final RoleNames ROLE = new RoleNames();

  private final TransactionRunner tx;
  private final RoleRepository roles;
  private final UserRepository users;
  private final UserRoleRepository userRoles;

  public CreateUserWithRoleUseCase(TransactionRunner tx, RoleRepository roles, UserRepository users, UserRoleRepository userRoles) {
    this.tx = tx;
    this.roles = roles;
    this.users = users;
    this.userRoles = userRoles;
  }

  public User execute(Input input, ActorContext actor) {
    Role role = roles.findByUuid(input.roleUuid()).orElseThrow(() -> new BadRequestError("Invalid roleUuid"));

    if (ROLE.TEACHER.equals(role.name())) throw new BadRequestError("Teachers must be created via POST /users/teachers");
    if (ROLE.ENTRERPRISE.equals(role.name())) throw new BadRequestError("ENTRERPRISE users must be created via company flows");

    String companyId = input.companyId() == null ? null : input.companyId().trim();
    if (!ROLE.SUPER_ADMIN.equals(role.name()) && (companyId == null || companyId.isBlank())) {
      throw new BadRequestError("companyId is required for this role");
    }

    if (ROLE.FINANCIAL.equals(role.name()) && !hasAny(actor.roles(), ROLE.ADMIN, ROLE.SUPER_ADMIN)) {
      throw new UnauthorizedError("Not allowed to create FINANCIAL users");
    }
    if (ROLE.SECRETARY.equals(role.name()) && !hasAny(actor.roles(), ROLE.ADMIN, ROLE.SUPER_ADMIN)) {
      throw new UnauthorizedError("Not allowed to create SECRETARY users");
    }

    String finalCompanyId = ROLE.SUPER_ADMIN.equals(role.name()) ? null : companyId;

    return tx.run(() -> {
      User user = users.create(new UserRepository.CreateInput(
          finalCompanyId,
          input.firstName(),
          input.lastName(),
          input.email(),
          input.password(),
          input.personRegistrationNumber()
      ));
      userRoles.create(user.uuid(), role.uuid());
      return user;
    });
  }

  public record Input(
      String roleUuid,
      String companyId,
      String firstName,
      String lastName,
      String email,
      String password,
      String personRegistrationNumber
  ) {}

  public record ActorContext(List<String> roles, String companyId) {}

  private static boolean hasAny(List<String> roles, String... required) {
    if (roles == null) return false;
    for (String r : required) if (roles.contains(r)) return true;
    return false;
  }

  private static final class RoleNames {
    final String SUPER_ADMIN = "SUPER_ADMIN";
    final String ADMIN = "ADMIN";
    final String TEACHER = "TEACHER";
    final String STUDENT = "STUDENT";
    final String FINANCIAL = "FINANCIAL";
    final String SECRETARY = "SECRETARY";
    final String ENTRERPRISE = "ENTRERPRISE";
  }
}

