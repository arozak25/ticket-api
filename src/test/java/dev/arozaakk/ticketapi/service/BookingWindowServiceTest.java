package dev.arozaakk.ticketapi.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.arozaakk.ticketapi.exception.WindowClosedException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class BookingWindowServiceTest {

    private final Instant now = Instant.parse("2026-03-01T13:00:00Z");
    private final BookingWindowService bookingWindowService =
            new BookingWindowService(Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void allowsBookingInsideWindow() {
        assertDoesNotThrow(
                () ->
                        bookingWindowService.assertBookingOpen(
                                now.minusSeconds(60), now.plusSeconds(60)));
    }

    @Test
    void rejectsBookingBeforeWindowStarts() {
        assertThrows(
                WindowClosedException.class,
                () ->
                        bookingWindowService.assertBookingOpen(
                                now.plusSeconds(1), now.plusSeconds(60)));
    }

    @Test
    void rejectsBookingAfterWindowEnds() {
        assertThrows(
                WindowClosedException.class,
                () ->
                        bookingWindowService.assertBookingOpen(
                                now.minusSeconds(60), now.minusSeconds(1)));
    }
}
