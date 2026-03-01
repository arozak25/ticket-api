package dev.arozaakk.ticketapi.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest(
        @NotNull Long concertId, @NotNull Long ticketTypeId, @NotNull @Min(1) Integer quantity) {}
