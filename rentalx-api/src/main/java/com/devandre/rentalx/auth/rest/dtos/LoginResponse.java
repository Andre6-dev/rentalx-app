package com.devandre.rentalx.auth.rest.dtos;

import com.devandre.rentalx.auth.domain.models.LoginResult;

import java.time.Instant;

public record LoginResponse(
    String token,
    Instant expiresAt,
    String refreshToken,
    Instant refreshTokenExpiresAt,
    Long userId,
    String name,
    String email,
    String role) {

  public static LoginResponse from(LoginResult result) {
    return new LoginResponse(
        result.accessToken(),
        result.accessTokenExpiresAt(),
        result.refreshToken(),
        result.refreshTokenExpiresAt(),
        result.userId(),
        result.name(),
        result.email(),
        result.role());
  }
}
