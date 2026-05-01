package com.identityservice.infrastructure.persistence.jpa.repo;

import com.identityservice.infrastructure.persistence.jpa.entity.UserCompanyEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCompanyJpaRepository extends JpaRepository<UserCompanyEntity, Long> {
  @Query("""
      select (count(uc) > 0)
      from UserCompanyEntity uc
      join uc.company c
      join uc.user u
      join u.roles ur
      where c.uuid = :companyUuid and ur.role.name = 'ENTRERPRISE'
      """)
  boolean companyHasEnterpriseUser(UUID companyUuid);
}

