package dev.arozaakk.ticketapi.dto;

import java.math.BigDecimal;

public record TicketTypeResponse(Long id, String name, BigDecimal price) {}
