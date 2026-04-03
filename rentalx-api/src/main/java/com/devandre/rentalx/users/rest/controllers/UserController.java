package com.devandre.rentalx.users.rest.controllers;

import com.devandre.rentalx.auth.AuthAPI;
import com.devandre.rentalx.users.domain.models.CreateUserCmd;
import com.devandre.rentalx.users.domain.models.Role;
import com.devandre.rentalx.users.rest.dtos.RegistrationRequest;
import com.devandre.rentalx.users.rest.dtos.RegistrationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@Tag(name = "Users API")
class UserController {
  private static final Logger LOG = LoggerFactory.getLogger(UserController.class);

  private final AuthAPI authAPI;

  UserController(AuthAPI authAPI) {
    this.authAPI = authAPI;
  }

  @PostMapping("/api/users")
  @Operation(summary = "Create user")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Created user successfully"),
  })
  ResponseEntity<RegistrationResponse> createUser(@RequestBody @Valid RegistrationRequest req) {
    LOG.info("Registration request for email: {}", req.email());
    var cmd = new CreateUserCmd(req.firstName(), req.lastName(), req.email(), req.password(), Role.ROLE_USER);
    authAPI.register(cmd);
    var response = new RegistrationResponse(req.firstName(), req.lastName(), req.email(), Role.ROLE_USER);
    return ResponseEntity.status(CREATED.value()).body(response);
  }
}
