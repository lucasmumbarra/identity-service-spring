package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.ports.UserCompanyRepository;
import com.identityservice.infrastructure.persistence.jpa.entity.UserCompanyEntity;
import com.identityservice.infrastructure.persistence.jpa.repo.CompanyJpaRepository;
import com.identityservice.infrastructure.persistence.jpa.repo.UserCompanyJpaRepository;
import com.identityservice.infrastructure.persistence.jpa.repo.UserJpaRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class UserCompanyRepositoryAdapter implements UserCompanyRepository {
  private final UserCompanyJpaRepository repo;
  private final UserJpaRepository users;
  private final CompanyJpaRepository companies;

  public UserCompanyRepositoryAdapter(UserCompanyJpaRepository repo, UserJpaRepository users, CompanyJpaRepository companies) {
    this.repo = repo;
    this.users = users;
    this.companies = companies;
  }

  @Override
  public void create(String userUuid, String companyUuid) {
    var user = users.findByUuid(UUID.fromString(userUuid)).orElseThrow();
    var company = companies.findByUuid(UUID.fromString(companyUuid)).orElseThrow();
    UserCompanyEntity e = new UserCompanyEntity();
    e.setUser(user);
    e.setCompany(company);
    repo.save(e);
  }
}

