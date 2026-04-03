package com.devandre.rentalx.auth;

import com.devandre.rentalx.auth.domain.AuthService;
import com.devandre.rentalx.users.domain.models.CreateUserCmd;
import com.devandre.rentalx.users.domain.models.UserDto;
import org.springframework.stereotype.Component;

@Component
public class AuthAPI {
  private final AuthService authService;

  AuthAPI(AuthService authService) {
    this.authService = authService;
  }

  public UserDto register(CreateUserCmd cmd) {
    return authService.register(cmd);
  }
}
