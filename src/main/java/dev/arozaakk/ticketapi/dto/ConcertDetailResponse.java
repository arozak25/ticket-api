package dev.arozaakk.ticketapi.dto;

import java.time.Instant;
import java.util.List;

public record ConcertDetailResponse(
        Long id,
        String name,
        String city,
        String venue,
        Instant concertStartAt,
        Instant salesStartAt,
        Instant salesEndAt,
        List<TicketTypeResponse> ticketTypes) {}
