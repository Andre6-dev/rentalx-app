package com.devandre.rentalx.auth.rest.dtos;

import jakarta.validation.constraints.NotBlank;

public record VerifyEmailRequest(
    @NotBlank(message = "Verification token is required") String token) {}
