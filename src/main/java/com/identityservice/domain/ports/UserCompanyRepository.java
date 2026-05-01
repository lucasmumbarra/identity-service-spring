package com.identityservice.domain.ports;

public interface UserCompanyRepository {
  void create(String userUuid, String companyUuid);
}

