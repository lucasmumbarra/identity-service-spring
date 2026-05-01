package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.model.Company;
import com.identityservice.domain.ports.CompanyRepository;
import com.identityservice.infrastructure.persistence.jpa.OffsetBasedPageRequest;
import com.identityservice.infrastructure.persistence.jpa.entity.CompanyEntity;
import com.identityservice.infrastructure.persistence.jpa.repo.CompanyJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class CompanyRepositoryAdapter implements CompanyRepository {
  private final CompanyJpaRepository repo;

  public CompanyRepositoryAdapter(CompanyJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public Company create(String companyId, String name, String companyRegistrationNumber) {
    CompanyEntity e = new CompanyEntity();
    e.setCompanyId(companyId);
    e.setName(name);
    e.setCompanyRegistrationNumber(companyRegistrationNumber);
    return toDomain(repo.save(e));
  }

  @Override
  public List<Company> findAll(Integer skip, Integer take) {
    int s = skip == null ? 0 : skip;
    int t = take == null ? 20 : take;
    var page = repo.findAllByOrderByIdAsc(new OffsetBasedPageRequest(s, t, Sort.by("id").ascending()));
    return page.getContent().stream().map(CompanyRepositoryAdapter::toDomain).toList();
  }

  @Override
  public Optional<Company> findByUuid(String uuid) {
    return repo.findByUuid(UUID.fromString(uuid)).map(CompanyRepositoryAdapter::toDomain);
  }

  @Override
  public Company updateByUuid(String uuid, String companyId, String name, String companyRegistrationNumber) {
    CompanyEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    if (companyId != null) e.setCompanyId(companyId);
    if (name != null) e.setName(name);
    if (companyRegistrationNumber != null) e.setCompanyRegistrationNumber(companyRegistrationNumber);
    return toDomain(repo.save(e));
  }

  @Override
  public Company deleteByUuid(String uuid) {
    CompanyEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    repo.delete(e);
    return toDomain(e);
  }

  private static Company toDomain(CompanyEntity e) {
    return new Company(
        e.getUuid().toString(),
        e.getCompanyId(),
        e.getName(),
        e.getCompanyRegistrationNumber(),
        e.getCreatedAt(),
        e.getUpdatedAt()
    );
  }
}

