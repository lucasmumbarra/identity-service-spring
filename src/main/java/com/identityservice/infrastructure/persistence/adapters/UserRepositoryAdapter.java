package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.model.User;
import com.identityservice.domain.ports.UserRepository;
import com.identityservice.infrastructure.persistence.jpa.OffsetBasedPageRequest;
import com.identityservice.infrastructure.persistence.jpa.entity.UserEntity;
import com.identityservice.infrastructure.persistence.jpa.repo.UserJpaRepository;
import com.identityservice.infrastructure.security.crypto.DataEncryptionService;
import com.identityservice.infrastructure.security.password.PasswordHasherService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class UserRepositoryAdapter implements UserRepository {
  private final UserJpaRepository repo;
  private final DataEncryptionService encryption;
  private final PasswordHasherService passwordHasher;

  public UserRepositoryAdapter(UserJpaRepository repo, DataEncryptionService encryption, PasswordHasherService passwordHasher) {
    this.repo = repo;
    this.encryption = encryption;
    this.passwordHasher = passwordHasher;
  }

  @Override
  public User create(CreateInput input) {
    UserEntity e = new UserEntity();
    e.setCompanyId(input.companyId());
    e.setFirstName(input.firstName());
    e.setLastName(input.lastName());
    e.setEmail(input.email());

    if (input.personRegistrationNumber() != null && !input.personRegistrationNumber().isBlank()) {
      e.setPersonRegistrationNumber(encryption.encrypt(input.personRegistrationNumber()));
      e.setPersonRegistrationNumberHash(encryption.hashDeterministic(input.personRegistrationNumber()));
    }

    e.setPassword(passwordHasher.hash(input.password()));
    return toDomain(repo.save(e));
  }

  @Override
  public List<User> findAll(Integer skip, Integer take) {
    int s = skip == null ? 0 : skip;
    int t = take == null ? 20 : take;
    var page = repo.findAllByOrderByIdAsc(new OffsetBasedPageRequest(s, t, Sort.by("id").ascending()));
    return page.getContent().stream().map(UserRepositoryAdapter::toDomain).toList();
  }

  @Override
  public Optional<User> findByUuid(String uuid) {
    return repo.findByUuid(UUID.fromString(uuid)).map(UserRepositoryAdapter::toDomain);
  }

  @Override
  public User updateByUuid(String uuid, UpdateInput input) {
    UserEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    if (input.companyId() != null) e.setCompanyId(input.companyId());
    if (input.firstName() != null) e.setFirstName(input.firstName());
    if (input.lastName() != null) e.setLastName(input.lastName());
    if (input.email() != null) e.setEmail(input.email());

    if (input.personRegistrationNumber() != null && !input.personRegistrationNumber().isBlank()) {
      e.setPersonRegistrationNumber(encryption.encrypt(input.personRegistrationNumber()));
      e.setPersonRegistrationNumberHash(encryption.hashDeterministic(input.personRegistrationNumber()));
    }

    if (input.password() != null && !input.password().isBlank()) {
      e.setPassword(passwordHasher.hash(input.password()));
    }

    return toDomain(repo.save(e));
  }

  @Override
  public User deleteByUuid(String uuid) {
    UserEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    repo.delete(e);
    return toDomain(e);
  }

  private static User toDomain(UserEntity e) {
    return new User(
        e.getUuid().toString(),
        e.getCompanyId(),
        e.getFirstName(),
        e.getLastName(),
        e.getEmail(),
        e.getCreatedAt(),
        e.getUpdatedAt()
    );
  }
}

