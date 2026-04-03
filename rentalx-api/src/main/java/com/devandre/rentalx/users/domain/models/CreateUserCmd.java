package com.devandre.rentalx.users.domain.models;

public record CreateUserCmd(
    String firstName, String lastName, String email, String password, Role role) {}
