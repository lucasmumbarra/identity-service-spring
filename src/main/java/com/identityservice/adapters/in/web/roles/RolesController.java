package com.identityservice.adapters.in.web.roles;

import com.identityservice.adapters.in.web.roles.dto.CreateRoleRequest;
import com.identityservice.adapters.in.web.roles.dto.RoleResponse;
import com.identityservice.adapters.in.web.roles.dto.UpdateRoleRequest;
import com.identityservice.application.usecases.roles.RolesCrud;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RolesController {
  private final RolesCrud crud;

  public RolesController(RolesCrud crud) {
    this.crud = crud;
  }

  @PostMapping
  public RoleResponse create(@RequestBody @Valid CreateRoleRequest req) {
    var role = crud.create(req.name(), req.description());
    return toResponse(role);
  }

  @GetMapping
  public List<RoleResponse> findAll(
      @RequestParam(value = "skip", required = false) Integer skip,
      @RequestParam(value = "take", required = false) Integer take
  ) {
    return crud.findAll(skip, take).stream().map(RolesController::toResponse).toList();
  }

  @GetMapping("/{uuid}")
  public RoleResponse findOne(@PathVariable String uuid) {
    return toResponse(crud.findByUuid(uuid));
  }

  @PatchMapping("/{uuid}")
  public RoleResponse update(@PathVariable String uuid, @RequestBody UpdateRoleRequest req) {
    return toResponse(crud.updateByUuid(uuid, req.name(), req.description()));
  }

  @DeleteMapping("/{uuid}")
  public RoleResponse remove(@PathVariable String uuid) {
    return toResponse(crud.deleteByUuid(uuid));
  }

  private static RoleResponse toResponse(com.identityservice.domain.model.Role role) {
    return new RoleResponse(role.uuid(), role.name(), role.description(), role.createdAt(), role.updatedAt());
  }
}

