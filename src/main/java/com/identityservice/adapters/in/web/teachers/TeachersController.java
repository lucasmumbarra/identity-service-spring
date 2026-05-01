package com.identityservice.adapters.in.web.teachers;

import com.identityservice.adapters.in.web.teachers.dto.CreateTeacherRequest;
import com.identityservice.adapters.in.web.teachers.dto.TeacherResponse;
import com.identityservice.adapters.in.web.teachers.dto.UpdateTeacherRequest;
import com.identityservice.application.usecases.teachers.TeachersCrud;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/teachers")
public class TeachersController {
  private final TeachersCrud crud;

  public TeachersController(TeachersCrud crud) {
    this.crud = crud;
  }

  @PostMapping
  public TeacherResponse create(@RequestBody @Valid CreateTeacherRequest req) {
    return toResponse(crud.create(req.userUuid(), req.subject()));
  }

  @GetMapping
  public List<TeacherResponse> findAll(
      @RequestParam(value = "skip", required = false) Integer skip,
      @RequestParam(value = "take", required = false) Integer take
  ) {
    return crud.findAll(skip, take).stream().map(TeachersController::toResponse).toList();
  }

  @GetMapping("/{uuid}")
  public TeacherResponse findOne(@PathVariable("uuid") String uuid) {
    return toResponse(crud.findByUuid(uuid));
  }

  @PatchMapping("/{uuid}")
  public TeacherResponse update(@PathVariable("uuid") String uuid, @RequestBody UpdateTeacherRequest req) {
    return toResponse(crud.updateByUuid(uuid, req.subject()));
  }

  @DeleteMapping("/{uuid}")
  public TeacherResponse remove(@PathVariable("uuid") String uuid) {
    return toResponse(crud.deleteByUuid(uuid));
  }

  private static TeacherResponse toResponse(com.identityservice.domain.model.Teacher t) {
    return new TeacherResponse(t.uuid(), t.userUuid(), t.subject(), t.createdAt(), t.updatedAt());
  }
}

