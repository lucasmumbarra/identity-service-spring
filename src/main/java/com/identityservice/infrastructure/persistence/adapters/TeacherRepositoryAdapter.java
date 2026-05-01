package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.model.Teacher;
import com.identityservice.domain.ports.TeacherRepository;
import com.identityservice.infrastructure.persistence.jpa.OffsetBasedPageRequest;
import com.identityservice.infrastructure.persistence.jpa.entity.TeacherEntity;
import com.identityservice.infrastructure.persistence.jpa.repo.TeacherJpaRepository;
import com.identityservice.infrastructure.persistence.jpa.repo.UserJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class TeacherRepositoryAdapter implements TeacherRepository {
  private final TeacherJpaRepository repo;
  private final UserJpaRepository users;

  public TeacherRepositoryAdapter(TeacherJpaRepository repo, UserJpaRepository users) {
    this.repo = repo;
    this.users = users;
  }

  @Override
  public Teacher create(String userUuid, String subject) {
    var user = users.findByUuid(UUID.fromString(userUuid)).orElseThrow();
    TeacherEntity e = new TeacherEntity();
    e.setUser(user);
    e.setSubject(subject);
    return toDomain(repo.save(e));
  }

  @Override
  public List<Teacher> findAll(Integer skip, Integer take) {
    int s = skip == null ? 0 : skip;
    int t = take == null ? 20 : take;
    var page = repo.findAllByOrderByIdAsc(new OffsetBasedPageRequest(s, t, Sort.by("id").ascending()));
    return page.getContent().stream().map(TeacherRepositoryAdapter::toDomain).toList();
  }

  @Override
  public Optional<Teacher> findByUuid(String uuid) {
    return repo.findByUuid(UUID.fromString(uuid)).map(TeacherRepositoryAdapter::toDomain);
  }

  @Override
  public Teacher updateByUuid(String uuid, String subject) {
    TeacherEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    if (subject != null) e.setSubject(subject);
    return toDomain(repo.save(e));
  }

  @Override
  public Teacher deleteByUuid(String uuid) {
    TeacherEntity e = repo.findByUuid(UUID.fromString(uuid)).orElseThrow();
    repo.delete(e);
    return toDomain(e);
  }

  private static Teacher toDomain(TeacherEntity e) {
    return new Teacher(
        e.getUuid().toString(),
        e.getUser().getUuid().toString(),
        e.getSubject(),
        e.getCreatedAt(),
        e.getUpdatedAt()
    );
  }
}

