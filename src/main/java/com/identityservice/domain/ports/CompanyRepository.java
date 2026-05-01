package com.identityservice.domain.ports;

import com.identityservice.domain.model.Company;
import java.util.List;
import java.util.Optional;

public interface CompanyRepository {
  Company create(String companyId, String name, String companyRegistrationNumber);

  List<Company> findAll(Integer skip, Integer take);

  Optional<Company> findByUuid(String uuid);

  Company updateByUuid(String uuid, String companyId, String name, String companyRegistrationNumber);

  Company deleteByUuid(String uuid);
}

