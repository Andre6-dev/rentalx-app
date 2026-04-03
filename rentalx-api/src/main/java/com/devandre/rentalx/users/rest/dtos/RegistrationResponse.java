package com.devandre.rentalx.users.rest.dtos;

import com.devandre.rentalx.users.domain.models.Role;

public record RegistrationResponse(String firstName, String lastName, String email, Role role) {}
