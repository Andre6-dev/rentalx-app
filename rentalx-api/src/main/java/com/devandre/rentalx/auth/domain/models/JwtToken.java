package com.devandre.rentalx.auth.domain.models;

import java.time.Instant;

public record JwtToken(String token, Instant expiresAt, String jwtId) {}
