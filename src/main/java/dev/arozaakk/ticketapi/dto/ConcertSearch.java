package dev.arozaakk.ticketapi.dto;

import java.time.LocalDate;

public record ConcertSearch(String keyword, String city, LocalDate dateFrom, LocalDate dateTo) {}
