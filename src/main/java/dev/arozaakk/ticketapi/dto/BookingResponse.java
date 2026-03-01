package dev.arozaakk.ticketapi.dto;

import dev.arozaakk.ticketapi.model.enums.BookingStatus;
import java.time.Instant;

public record BookingResponse(
        Long bookingId,
        BookingStatus status,
        Long concertId,
        Long ticketTypeId,
        Integer quantity,
        Instant createdAt) {}
