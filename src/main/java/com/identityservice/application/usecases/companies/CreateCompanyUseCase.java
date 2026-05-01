package com.identityservice.application.usecases.companies;

import com.identityservice.application.errors.BadRequestError;
import com.identityservice.application.errors.UnauthorizedError;
import com.identityservice.domain.model.Company;
import com.identityservice.domain.model.Role;
import com.identityservice.domain.model.User;
import com.identityservice.domain.ports.CompanyRepository;
import com.identityservice.domain.ports.RoleRepository;
import com.identityservice.domain.ports.TransactionRunner;
import com.identityservice.domain.ports.UserCompanyRepository;
import com.identityservice.domain.ports.UserRepository;
import com.identityservice.domain.ports.UserRoleRepository;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class CreateCompanyUseCase {
  private static final Set<String> ALLOWED = Set.of("SUPER_ADMIN", "ADMIN");

  private final TransactionRunner tx;
  private final CompanyRepository companies;
  private final RoleRepository roles;
  private final UserRepository users;
  private final UserRoleRepository userRoles;
  private final UserCompanyRepository userCompanies;

  public CreateCompanyUseCase(
      TransactionRunner tx,
      CompanyRepository companies,
      RoleRepository roles,
      UserRepository users,
      UserRoleRepository userRoles,
      UserCompanyRepository userCompanies
  ) {
    this.tx = tx;
    this.companies = companies;
    this.roles = roles;
    this.users = users;
    this.userRoles = userRoles;
    this.userCompanies = userCompanies;
  }

  public Result execute(Input input, ActorContext actor) {
    boolean allowed = actor.roles().stream().anyMatch(ALLOWED::contains);
    if (!allowed) throw new UnauthorizedError("Not allowed to create companies");

    if (input.companyId() == null || input.companyId().isBlank()) throw new BadRequestError("companyId is required");

    Role enterpriseRole = roles.findByName("ENTRERPRISE")
        .orElseThrow(() -> new BadRequestError("ENTRERPRISE role not found (seed required)"));

    return tx.run(() -> {
      Company company = companies.create(
          input.companyId().trim(),
          input.name(),
          input.companyRegistrationNumber()
      );

      User defaultUser = null;
      if (input.defaultUser() != null) {
        DefaultUser du = input.defaultUser();
        defaultUser = users.create(new UserRepository.CreateInput(
            company.companyId(),
            du.firstName(),
            du.lastName(),
            du.email(),
            du.password(),
            null
        ));
        userRoles.create(defaultUser.uuid(), enterpriseRole.uuid());
        userCompanies.create(defaultUser.uuid(), company.uuid());
      }

      return new Result(company, defaultUser);
    });
  }

  public record ActorContext(java.util.List<String> roles) {}

  public record DefaultUser(String firstName, String lastName, String email, String password) {}

  public record Input(String companyId, String name, String companyRegistrationNumber, DefaultUser defaultUser) {}

  public record Result(Company company, User defaultUser) {}
}

