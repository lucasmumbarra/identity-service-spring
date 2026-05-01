package com.identityservice.domain.ports;

public interface CompanyAccessQuery {
  boolean companyHasEnterpriseUser(String companyUuid);
}

