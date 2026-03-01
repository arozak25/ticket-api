package dev.arozaakk.ticketapi.dto;

import java.time.Instant;

public record ErrorResponse(String error, String message, Instant serverTime) {}
