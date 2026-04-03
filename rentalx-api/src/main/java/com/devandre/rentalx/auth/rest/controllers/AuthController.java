package com.devandre.rentalx.auth.rest.controllers;

import com.devandre.rentalx.auth.domain.AuthService;
import com.devandre.rentalx.auth.domain.models.LoginCmd;
import com.devandre.rentalx.auth.rest.dtos.ApiMessageResponse;
import com.devandre.rentalx.auth.rest.dtos.LoginRequest;
import com.devandre.rentalx.auth.rest.dtos.LoginResponse;
import com.devandre.rentalx.auth.rest.dtos.LogoutRequest;
import com.devandre.rentalx.auth.rest.dtos.PasswordResetRequest;
import com.devandre.rentalx.auth.rest.dtos.RefreshTokenRequest;
import com.devandre.rentalx.auth.rest.dtos.ResetPasswordRequest;
import com.devandre.rentalx.auth.rest.dtos.VerifyEmailRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Auth API")
class AuthController {
  private static final Logger LOG = LoggerFactory.getLogger(AuthController.class);
  private final AuthService authService;

  AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/api/login")
  @Operation(summary = "Authenticate user")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Returns successful authentication response"),
      @ApiResponse(responseCode = "401", description = "Invalid credentials"),
  })
  LoginResponse login(@RequestBody @Valid LoginRequest req) {
    LOG.info("Login request for email: {}", req.email());
    var result = authService.authenticate(new LoginCmd(req.email(), req.password()));
    return LoginResponse.from(result);
  }

  @PostMapping("/api/auth/login")
  @Operation(summary = "Authenticate user using the auth namespace")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Returns successful authentication response"),
      @ApiResponse(responseCode = "401", description = "Invalid credentials"),
  })
  LoginResponse authLogin(@RequestBody @Valid LoginRequest req) {
    return login(req);
  }

  @PostMapping("/api/auth/refresh")
  @Operation(summary = "Refresh access token")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Returns a new access token and refresh token"),
      @ApiResponse(responseCode = "401", description = "Invalid refresh token"),
  })
  LoginResponse refresh(@RequestBody @Valid RefreshTokenRequest req) {
    LOG.info("Refresh token request received");
    return LoginResponse.from(authService.refresh(req.refreshToken()));
  }

  @PostMapping("/api/auth/verify-email")
  @Operation(summary = "Verify user email")
  ApiMessageResponse verifyEmail(@RequestBody @Valid VerifyEmailRequest req) {
    authService.verifyEmail(req.token());
    return new ApiMessageResponse("Email verified successfully");
  }

  @PostMapping("/api/auth/password-reset/request")
  @Operation(summary = "Request password reset")
  ApiMessageResponse requestPasswordReset(@RequestBody @Valid PasswordResetRequest req) {
    authService.requestPasswordReset(req.email());
    return new ApiMessageResponse("If the email exists, a password reset token has been sent");
  }

  @PostMapping("/api/auth/password-reset/reset")
  @Operation(summary = "Reset password")
  ApiMessageResponse resetPassword(@RequestBody @Valid ResetPasswordRequest req) {
    authService.resetPassword(req.token(), req.newPassword());
    return new ApiMessageResponse("Password reset successfully");
  }

  @PostMapping("/api/auth/logout")
  @Operation(summary = "Logout current session")
  ApiMessageResponse logout(
      Authentication authentication,
      @AuthenticationPrincipal Jwt jwt,
      @RequestBody @Valid LogoutRequest req) {
    authService.logout(authentication, jwt.getId(), jwt.getExpiresAt(), req.refreshToken());
    return new ApiMessageResponse("Logged out successfully");
  }
}
