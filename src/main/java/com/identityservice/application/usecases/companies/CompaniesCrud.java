package com.identityservice.application.usecases.companies;

import com.identityservice.application.errors.NotFoundError;
import com.identityservice.domain.model.Company;
import com.identityservice.domain.ports.CompanyRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CompaniesCrud {
  private final CompanyRepository companies;

  public CompaniesCrud(CompanyRepository companies) {
    this.companies = companies;
  }

  public List<Company> findAll(Integer skip, Integer take) {
    return companies.findAll(skip, take);
  }

  public Company findByUuid(String uuid) {
    return companies.findByUuid(uuid).orElseThrow(() -> new NotFoundError("Company not found"));
  }

  public Company updateByUuid(String uuid, String companyId, String name, String companyRegistrationNumber) {
    findByUuid(uuid);
    return companies.updateByUuid(uuid, companyId, name, companyRegistrationNumber);
  }

  public Company deleteByUuid(String uuid) {
    findByUuid(uuid);
    return companies.deleteByUuid(uuid);
  }
}

