package com.identityservice.infrastructure.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "company")
public class CompanyEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, columnDefinition = "uuid")
  private java.util.UUID uuid;

  @Column(name = "company_id", nullable = false, unique = true)
  private String companyId;

  @Column(nullable = false)
  private String name;

  @Column(name = "company_registration_number", nullable = false)
  private String companyRegistrationNumber;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @PrePersist
  void prePersist() {
    Instant now = Instant.now();
    if (uuid == null) uuid = java.util.UUID.randomUUID();
    if (createdAt == null) createdAt = now;
    if (updatedAt == null) updatedAt = now;
  }

  @PreUpdate
  void preUpdate() {
    updatedAt = Instant.now();
  }

  public Long getId() { return id; }
  public java.util.UUID getUuid() { return uuid; }
  public String getCompanyId() { return companyId; }
  public void setCompanyId(String companyId) { this.companyId = companyId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getCompanyRegistrationNumber() { return companyRegistrationNumber; }
  public void setCompanyRegistrationNumber(String companyRegistrationNumber) { this.companyRegistrationNumber = companyRegistrationNumber; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
}

