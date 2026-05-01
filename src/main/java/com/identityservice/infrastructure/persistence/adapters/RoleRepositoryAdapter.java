package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.model.Role;
import com.identityservice.domain.ports.RoleRepository;
import com.identityservice.infrastructure.persistence.jpa.OffsetBasedPageRequest;
import com.identityservice.infrastructure.persistence.jpa.entity.RoleEntity;
import com.identityservice.infrastructure.persistence.jpa.repo.RoleJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class RoleRepositoryAdapter implements RoleRepository {
  private final RoleJpaRepository repo;

  public RoleRepositoryAdapter(RoleJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public Role create(String name, String description) {
    RoleEntity e = new RoleEntity();
    e.setName(name);
    e.setDescription(description);
    return toDomain(repo.save(e));
  }

  @Override
  public List<Role> findAll(Integer skip, Integer take) {
    int s = skip == null ? 0 : skip;
    int t = take == null ? 20 : take;
    var page = repo.findAllByOrderByIdAsc(new OffsetBasedPageRequest(s, t, Sort.by("id").ascending()));
    return page.getContent().stream().map(RoleRepositoryAdapter::toDomain).toList();
  }

  @Override
  public Optional<Role> findByUuid(String uuid) {
    return repo.findByUuid(UUID.fromString(uuid)).map(RoleRepositoryAdapter::toDomain);
  }

  @Override
  public Optional<Role> findByName(String name) {
    return repo.findByName(name).map(RoleRepositoryAdapter::toDomain);
  }

  @Override
  public Role updateByUuid(String uuid, String name, String description) {
    RoleEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    if (name != null) e.setName(name);
    if (description != null) e.setDescription(description);
    return toDomain(repo.save(e));
  }

  @Override
  public Role deleteByUuid(String uuid) {
    RoleEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    repo.delete(e);
    return toDomain(e);
  }

  private static Role toDomain(RoleEntity e) {
    return new Role(
        e.getUuid().toString(),
        e.getName(),
        e.getDescription(),
        e.getCreatedAt(),
        e.getUpdatedAt()
    );
  }
}

