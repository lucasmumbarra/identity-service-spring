package com.identityservice.adapters.in.web.users;

import com.identityservice.adapters.in.web.security.Authz;
import com.identityservice.adapters.in.web.users.dto.CreateTeacherUserRequest;
import com.identityservice.adapters.in.web.users.dto.CreateUserRequest;
import com.identityservice.adapters.in.web.users.dto.UpdateUserRequest;
import com.identityservice.adapters.in.web.users.dto.UserResponse;
import com.identityservice.application.usecases.users.CreateTeacherUserUseCase;
import com.identityservice.application.usecases.users.CreateUserWithRoleUseCase;
import com.identityservice.application.usecases.users.UsersCrud;
import com.identityservice.domain.ports.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UsersController {
  private final UsersCrud crud;
  private final CreateUserWithRoleUseCase createWithRole;
  private final CreateTeacherUserUseCase createTeacher;

  public UsersController(UsersCrud crud, CreateUserWithRoleUseCase createWithRole, CreateTeacherUserUseCase createTeacher) {
    this.crud = crud;
    this.createWithRole = createWithRole;
    this.createTeacher = createTeacher;
  }

  @PostMapping
  public UserResponse create(@RequestBody @Valid CreateUserRequest req) {
    Authz.requireAnyRole("SUPER_ADMIN", "ADMIN");
    var payload = Authz.requirePayload();
    var user = createWithRole.execute(
        new CreateUserWithRoleUseCase.Input(
            req.roleUuid(),
            req.companyId(),
            req.firstName(),
            req.lastName(),
            req.email(),
            req.password(),
            req.personRegistrationNumber()
        ),
        new CreateUserWithRoleUseCase.ActorContext(
            payload.roles() == null ? List.of() : payload.roles(),
            payload.companyId()
        )
    );
    return toResponse(user);
  }

  @PostMapping("/teachers")
  public UserResponse createTeacherUser(@RequestBody @Valid CreateTeacherUserRequest req) {
    Authz.requireAnyRole("SUPER_ADMIN", "ADMIN", "SECRETARY");
    var payload = Authz.requirePayload();
    var user = createTeacher.execute(
        new CreateTeacherUserUseCase.Input(
            req.companyId(),
            req.firstName(),
            req.lastName(),
            req.email(),
            req.password(),
            req.personRegistrationNumber()
        ),
        new CreateTeacherUserUseCase.ActorContext(payload.roles() == null ? List.of() : payload.roles())
    );
    return toResponse(user);
  }

  @GetMapping
  public List<UserResponse> findAll(
      @RequestParam(value = "skip", required = false) Integer skip,
      @RequestParam(value = "take", required = false) Integer take
  ) {
    return crud.findAll(skip, take).stream().map(UsersController::toResponse).toList();
  }

  @GetMapping("/{uuid}")
  public UserResponse findOne(@PathVariable("uuid") String uuid) {
    return toResponse(crud.findByUuid(uuid));
  }

  @PatchMapping("/{uuid}")
  public UserResponse update(@PathVariable("uuid") String uuid, @RequestBody UpdateUserRequest req) {
    var user = crud.updateByUuid(uuid, new UserRepository.UpdateInput(
        req.companyId(),
        req.firstName(),
        req.lastName(),
        req.email(),
        req.password(),
        req.personRegistrationNumber()
    ));
    return toResponse(user);
  }

  @DeleteMapping("/{uuid}")
  public UserResponse remove(@PathVariable("uuid") String uuid) {
    return toResponse(crud.deleteByUuid(uuid));
  }

  public static UserResponse toResponse(com.identityservice.domain.model.User u) {
    return new UserResponse(u.uuid(), u.companyId(), u.firstName(), u.lastName(), u.email(), u.createdAt(), u.updatedAt());
  }
}

