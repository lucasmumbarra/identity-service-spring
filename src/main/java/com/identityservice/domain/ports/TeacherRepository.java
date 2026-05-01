package com.identityservice.domain.ports;

import com.identityservice.domain.model.Teacher;
import java.util.List;
import java.util.Optional;

public interface TeacherRepository {
  Teacher create(String userUuid, String subject);

  List<Teacher> findAll(Integer skip, Integer take);

  Optional<Teacher> findByUuid(String uuid);

  Teacher updateByUuid(String uuid, String subject);

  Teacher deleteByUuid(String uuid);
}

