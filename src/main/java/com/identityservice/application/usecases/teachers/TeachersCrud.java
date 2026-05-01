package com.identityservice.application.usecases.teachers;

import com.identityservice.application.errors.NotFoundError;
import com.identityservice.domain.model.Teacher;
import com.identityservice.domain.ports.TeacherRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TeachersCrud {
  private final TeacherRepository teachers;

  public TeachersCrud(TeacherRepository teachers) {
    this.teachers = teachers;
  }

  public Teacher create(String userUuid, String subject) {
    return teachers.create(userUuid, subject);
  }

  public List<Teacher> findAll(Integer skip, Integer take) {
    return teachers.findAll(skip, take);
  }

  public Teacher findByUuid(String uuid) {
    return teachers.findByUuid(uuid).orElseThrow(() -> new NotFoundError("Teacher not found"));
  }

  public Teacher updateByUuid(String uuid, String subject) {
    findByUuid(uuid);
    return teachers.updateByUuid(uuid, subject);
  }

  public Teacher deleteByUuid(String uuid) {
    findByUuid(uuid);
    return teachers.deleteByUuid(uuid);
  }
}

