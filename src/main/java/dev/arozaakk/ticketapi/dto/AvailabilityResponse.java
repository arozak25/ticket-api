package dev.arozaakk.ticketapi.dto;

import java.time.Instant;

public record AvailabilityResponse(
        Long concertId,
        Long ticketTypeId,
        Integer remainingTickets,
        Instant salesStartAt,
        Instant salesEndAt,
        Instant serverTime) {}
