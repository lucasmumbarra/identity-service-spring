package com.identityservice.adapters.in.web.companies;

import com.identityservice.adapters.in.web.companies.dto.CompanyResponse;
import com.identityservice.adapters.in.web.companies.dto.CreateCompanyRequest;
import com.identityservice.adapters.in.web.companies.dto.DefaultCompanyUserRequest;
import com.identityservice.adapters.in.web.companies.dto.UpdateCompanyRequest;
import com.identityservice.adapters.in.web.security.Authz;
import com.identityservice.application.usecases.companies.CompaniesCrud;
import com.identityservice.application.usecases.companies.CreateCompanyUseCase;
import com.identityservice.application.usecases.companies.EnterpriseAddAccessUserUseCase;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/companies")
public class CompaniesController {
  private final CompaniesCrud crud;
  private final CreateCompanyUseCase createCompany;
  private final EnterpriseAddAccessUserUseCase addAccess;

  public CompaniesController(CompaniesCrud crud, CreateCompanyUseCase createCompany, EnterpriseAddAccessUserUseCase addAccess) {
    this.crud = crud;
    this.createCompany = createCompany;
    this.addAccess = addAccess;
  }

  @PostMapping
  public CompanyResponse create(@RequestBody @Valid CreateCompanyRequest req) {
    Authz.requireAnyRole("SUPER_ADMIN", "ADMIN");
    var payload = Authz.requirePayload();
    var result = createCompany.execute(
        new CreateCompanyUseCase.Input(
            req.companyId(),
            req.name(),
            req.companyRegistrationNumber(),
            req.defaultUser() == null ? null : new CreateCompanyUseCase.DefaultUser(
                req.defaultUser().firstName(),
                req.defaultUser().lastName(),
                req.defaultUser().email(),
                req.defaultUser().password()
            )
        ),
        new CreateCompanyUseCase.ActorContext(payload.roles() == null ? List.of() : payload.roles())
    );
    return toResponse(result.company());
  }

  @PostMapping("/{uuid}/users")
  public com.identityservice.adapters.in.web.users.dto.UserResponse addAccessUser(
      @PathVariable("uuid") String uuid,
      @RequestBody @Valid DefaultCompanyUserRequest req
  ) {
    Authz.requireAnyRole("ENTRERPRISE");
    var payload = Authz.requirePayload();
    var user = addAccess.execute(
        uuid,
        new EnterpriseAddAccessUserUseCase.Input(req.firstName(), req.lastName(), req.email(), req.password()),
        new EnterpriseAddAccessUserUseCase.ActorContext(payload.roles() == null ? List.of() : payload.roles(), payload.companyId())
    );
    return com.identityservice.adapters.in.web.users.UsersController.toResponse(user);
  }

  @GetMapping
  public List<CompanyResponse> findAll(
      @RequestParam(value = "skip", required = false) Integer skip,
      @RequestParam(value = "take", required = false) Integer take
  ) {
    return crud.findAll(skip, take).stream().map(CompaniesController::toResponse).toList();
  }

  @GetMapping("/{uuid}")
  public CompanyResponse findOne(@PathVariable("uuid") String uuid) {
    return toResponse(crud.findByUuid(uuid));
  }

  @PatchMapping("/{uuid}")
  public CompanyResponse update(@PathVariable("uuid") String uuid, @RequestBody UpdateCompanyRequest req) {
    return toResponse(crud.updateByUuid(uuid, req.companyId(), req.name(), req.companyRegistrationNumber()));
  }

  @DeleteMapping("/{uuid}")
  public CompanyResponse remove(@PathVariable("uuid") String uuid) {
    return toResponse(crud.deleteByUuid(uuid));
  }

  private static CompanyResponse toResponse(com.identityservice.domain.model.Company c) {
    return new CompanyResponse(c.uuid(), c.companyId(), c.name(), c.companyRegistrationNumber(), c.createdAt(), c.updatedAt());
  }
}

