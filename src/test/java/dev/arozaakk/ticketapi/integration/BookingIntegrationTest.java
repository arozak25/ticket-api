package dev.arozaakk.ticketapi.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.arozaakk.ticketapi.dto.BookingResponse;
import dev.arozaakk.ticketapi.dto.CreateBookingRequest;
import dev.arozaakk.ticketapi.exception.ApiException;
import dev.arozaakk.ticketapi.exception.SoldOutException;
import dev.arozaakk.ticketapi.model.enums.BookingStatus;
import dev.arozaakk.ticketapi.service.BookingService;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BookingIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM booking_requests");
        jdbcTemplate.update("DELETE FROM bookings");
        jdbcTemplate.update("DELETE FROM concert_inventory");
        jdbcTemplate.update("DELETE FROM ticket_types");
        jdbcTemplate.update("DELETE FROM concerts");
    }

    @Test
    void booksTicketsAndDecrementsInventory() {
        insertConcertGraph(101L, 201L, 10);

        BookingResponse response =
                bookingService.createBooking(
                        "booking-success", new CreateBookingRequest(101L, 201L, 2));

        assertThat(response.status()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.concertId()).isEqualTo(101L);
        assertThat(response.ticketTypeId()).isEqualTo(201L);
        assertThat(response.quantity()).isEqualTo(2);

        Integer remaining =
                jdbcTemplate.queryForObject(
                        "SELECT remaining FROM concert_inventory WHERE concert_id = ? AND ticket_type_id = ?",
                        Integer.class,
                        101L,
                        201L);
        assertThat(remaining).isEqualTo(8);
    }

    @Test
    void returnsSoldOutWhenInventoryIsInsufficient() {
        insertConcertGraph(102L, 202L, 1);

        assertThatThrownBy(
                        () ->
                                bookingService.createBooking(
                                        "booking-sold-out",
                                        new CreateBookingRequest(102L, 202L, 2)))
                .isInstanceOf(SoldOutException.class);
    }

    @Test
    void capsConfirmedBookingsAtAvailableCapacityUnderConcurrency() throws Exception {
        insertConcertGraph(103L, 203L, 1000);

        ExecutorService executorService = Executors.newFixedThreadPool(32);
        CountDownLatch ready = new CountDownLatch(2000);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();

        for (int index = 0; index < 2000; index++) {
            final int requestNumber = index;
            futures.add(
                    executorService.submit(
                            () -> {
                                ready.countDown();
                                start.await(10, TimeUnit.SECONDS);
                                try {
                                    bookingService.createBooking(
                                            "concurrent-" + requestNumber,
                                            new CreateBookingRequest(103L, 203L, 1));
                                    return true;
                                } catch (ApiException ex) {
                                    return false;
                                }
                            }));
        }

        ready.await(10, TimeUnit.SECONDS);
        start.countDown();

        int confirmed = 0;
        for (Future<Boolean> future : futures) {
            if (future.get(10, TimeUnit.SECONDS)) {
                confirmed++;
            }
        }
        executorService.shutdownNow();

        Integer bookingCount =
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM bookings WHERE concert_id = ? AND status = 'CONFIRMED'",
                        Integer.class,
                        103L);
        Integer remaining =
                jdbcTemplate.queryForObject(
                        "SELECT remaining FROM concert_inventory WHERE concert_id = ? AND ticket_type_id = ?",
                        Integer.class,
                        103L,
                        203L);

        assertThat(confirmed).isEqualTo(1000);
        assertThat(bookingCount).isEqualTo(1000);
        assertThat(remaining).isEqualTo(0);
    }

    private void insertConcertGraph(long concertId, long ticketTypeId, int remaining) {
        Instant now = Instant.now();
        jdbcTemplate.update(
                """
                INSERT INTO concerts (
                    id, name, city, venue, concert_start_at, sales_start_at, sales_end_at, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                concertId,
                "Test Concert " + concertId,
                "Jakarta",
                "Main Hall",
                Timestamp.from(now.plusSeconds(86_400)),
                Timestamp.from(now.minusSeconds(3_600)),
                Timestamp.from(now.plusSeconds(3_600)),
                Timestamp.from(now),
                Timestamp.from(now));
        jdbcTemplate.update(
                """
                INSERT INTO ticket_types (
                    id, concert_id, name, price, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?)
                """,
                ticketTypeId,
                concertId,
                "Regular",
                BigDecimal.valueOf(99.99),
                Timestamp.from(now),
                Timestamp.from(now));
        jdbcTemplate.update(
                """
                INSERT INTO concert_inventory (
                    concert_id, ticket_type_id, remaining, updated_at
                ) VALUES (?, ?, ?, ?)
                """,
                concertId,
                ticketTypeId,
                remaining,
                Timestamp.from(now));
    }
}
