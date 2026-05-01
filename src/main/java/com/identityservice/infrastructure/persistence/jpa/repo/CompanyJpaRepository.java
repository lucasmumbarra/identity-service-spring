package com.identityservice.infrastructure.persistence.jpa.repo;

import com.identityservice.infrastructure.persistence.jpa.entity.CompanyEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyJpaRepository extends JpaRepository<CompanyEntity, Long> {
  Optional<CompanyEntity> findByUuid(UUID uuid);
  Optional<CompanyEntity> findByCompanyId(String companyId);
  Page<CompanyEntity> findAllByOrderByIdAsc(Pageable pageable);
}

