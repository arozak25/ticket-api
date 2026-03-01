package dev.arozaakk.ticketapi.service;

import dev.arozaakk.ticketapi.exception.WindowClosedException;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingWindowService {

    private final Clock clock;

    public void assertBookingOpen(Instant salesStartAt, Instant salesEndAt) {
        Instant now = clock.instant();
        if (now.isBefore(salesStartAt) || now.isAfter(salesEndAt)) {
            throw new WindowClosedException("The booking window is closed.");
        }
    }

    public Instant currentTime() {
        return clock.instant();
    }
}
