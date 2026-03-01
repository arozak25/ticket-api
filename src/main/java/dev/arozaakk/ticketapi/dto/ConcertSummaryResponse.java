package dev.arozaakk.ticketapi.dto;

import java.time.Instant;

public record ConcertSummaryResponse(
        Long id, String name, String city, String venue, Instant concertStartAt) {}
