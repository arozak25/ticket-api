package dev.arozaakk.ticketapi.model;

import jakarta.validation.constraints.NotBlank;

public record AuthTokenCreate(@NotBlank String username, @NotBlank String password) {}
