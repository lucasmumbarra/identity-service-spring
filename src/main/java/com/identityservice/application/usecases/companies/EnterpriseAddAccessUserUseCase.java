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
import org.springframework.stereotype.Service;

@Service
public class EnterpriseAddAccessUserUseCase {
  private final TransactionRunner tx;
  private final CompanyRepository companies;
  private final RoleRepository roles;
  private final UserRepository users;
  private final UserRoleRepository userRoles;
  private final UserCompanyRepository userCompanies;

  public EnterpriseAddAccessUserUseCase(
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

  public User execute(String companyUuid, Input input, ActorContext actor) {
    if (!actor.roles().contains("ENTRERPRISE")) throw new UnauthorizedError("Only ENTRERPRISE can add access users");

    Company company = companies.findByUuid(companyUuid).orElseThrow(() -> new BadRequestError("Invalid companyUuid"));

    if (actor.companyId() == null || !actor.companyId().equals(company.companyId())) {
      throw new UnauthorizedError("Cannot add users for another company");
    }

    Role enterpriseRole = roles.findByName("ENTRERPRISE")
        .orElseThrow(() -> new BadRequestError("ENTRERPRISE role not found (seed required)"));

    return tx.run(() -> {
      User user = users.create(new UserRepository.CreateInput(
          company.companyId(),
          input.firstName(),
          input.lastName(),
          input.email(),
          input.password(),
          null
      ));

      userRoles.create(user.uuid(), enterpriseRole.uuid());
      userCompanies.create(user.uuid(), company.uuid());
      return user;
    });
  }

  public record Input(String firstName, String lastName, String email, String password) {}
  public record ActorContext(java.util.List<String> roles, String companyId) {}
}

