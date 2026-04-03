package com.devandre.rentalx.auth.rest.dtos;

import jakarta.validation.constraints.NotEmpty;

public record RefreshTokenRequest(
    @NotEmpty(message = "Refresh token is required") String refreshToken) {}
