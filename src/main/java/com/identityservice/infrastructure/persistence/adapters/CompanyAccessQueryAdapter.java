package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.ports.CompanyAccessQuery;
import com.identityservice.infrastructure.persistence.jpa.repo.UserCompanyJpaRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CompanyAccessQueryAdapter implements CompanyAccessQuery {
  private final UserCompanyJpaRepository repo;

  public CompanyAccessQueryAdapter(UserCompanyJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public boolean companyHasEnterpriseUser(String companyUuid) {
    return repo.companyHasEnterpriseUser(UUID.fromString(companyUuid));
  }
}

