package com.devandre.rentalx.auth.domain.models;

import java.time.Instant;

public record LoginResult(
    String accessToken,
    Instant accessTokenExpiresAt,
    String refreshToken,
    Instant refreshTokenExpiresAt,
    Long userId,
    String name,
    String email,
    String role) {}
