package com.devandre.rentalx.users.rest.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegistrationRequest(
    @NotBlank(message = "First Name is required") String firstName,

    @NotBlank(message = "Last Name is required") String lastName,

    @NotBlank(message = "Email is required") @Email(message = "Invalid email address") String email,

    @NotBlank(message = "Password is required") String password) {}
