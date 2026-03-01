package dev.arozaakk.ticketapi.service;

import dev.arozaakk.ticketapi.dto.BookingResponse;
import dev.arozaakk.ticketapi.dto.CreateBookingRequest;
import dev.arozaakk.ticketapi.entity.Booking;
import dev.arozaakk.ticketapi.entity.BookingRequestRecord;
import dev.arozaakk.ticketapi.entity.Concert;
import dev.arozaakk.ticketapi.entity.TicketType;
import dev.arozaakk.ticketapi.exception.DuplicateRequestException;
import dev.arozaakk.ticketapi.exception.InvalidRequestException;
import dev.arozaakk.ticketapi.exception.ResourceNotFoundException;
import dev.arozaakk.ticketapi.exception.SoldOutException;
import dev.arozaakk.ticketapi.model.enums.BookingStatus;
import dev.arozaakk.ticketapi.repository.BookingRepository;
import dev.arozaakk.ticketapi.repository.BookingRequestRecordRepository;
import dev.arozaakk.ticketapi.repository.ConcertInventoryRepository;
import dev.arozaakk.ticketapi.repository.TicketTypeRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final ConcertService concertService;
    private final TicketTypeRepository ticketTypeRepository;
    private final ConcertInventoryRepository concertInventoryRepository;
    private final BookingRepository bookingRepository;
    private final BookingRequestRecordRepository bookingRequestRecordRepository;
    private final BookingWindowService bookingWindowService;
    private final Clock clock;

    @Transactional
    public BookingResponse createBooking(String idempotencyKey, CreateBookingRequest request) {
        String normalizedKey = normalizeIdempotencyKey(idempotencyKey);
        String requestHash = requestHash(request);
        Optional<BookingResponse> existingResponse =
                tryReuseExistingBooking(normalizedKey, requestHash, clock.instant());
        if (existingResponse.isPresent()) {
            return existingResponse.get();
        }

        Concert concert = concertService.getConcertEntity(request.concertId());
        TicketType ticketType =
                ticketTypeRepository
                        .findByIdAndConcertId(request.ticketTypeId(), request.concertId())
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Ticket type was not found for this concert."));

        bookingWindowService.assertBookingOpen(concert.getSalesStartAt(), concert.getSalesEndAt());
        Instant now = clock.instant();
        int affectedRows =
                concertInventoryRepository.decrementIfEnough(
                        request.concertId(), ticketType.getId(), request.quantity(), now);
        if (affectedRows == 0) {
            throw new SoldOutException("Not enough tickets remaining.");
        }

        Booking booking =
                bookingRepository.save(
                        Booking.builder()
                                .concertId(concert.getId())
                                .ticketTypeId(ticketType.getId())
                                .quantity(request.quantity())
                                .status(BookingStatus.CONFIRMED)
                                .idempotencyKey(normalizedKey)
                                .createdAt(now)
                                .build());

        BookingRequestRecord requestRecord =
                bookingRequestRecordRepository
                        .findById(normalizedKey)
                        .orElseThrow(
                                () ->
                                        new InvalidRequestException(
                                                "Idempotency key state could not be loaded."));
        requestRecord.setBookingId(booking.getId());

        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId) {
        Booking booking =
                bookingRepository
                        .findById(bookingId)
                        .orElseThrow(() -> new ResourceNotFoundException("Booking was not found."));
        return toResponse(booking);
    }

    private String normalizeIdempotencyKey(String idempotencyKey) {
        if (!StringUtils.hasText(idempotencyKey)) {
            throw new InvalidRequestException("Idempotency-Key header is required.");
        }
        return idempotencyKey.trim();
    }

    private Optional<BookingResponse> tryReuseExistingBooking(
            String idempotencyKey, String requestHash, Instant now) {
        try {
            bookingRequestRecordRepository.saveAndFlush(
                    BookingRequestRecord.builder()
                            .idempotencyKey(idempotencyKey)
                            .requestHash(requestHash)
                            .createdAt(now)
                            .build());
            return Optional.empty();
        } catch (DataIntegrityViolationException ex) {
            BookingRequestRecord existingRecord =
                    bookingRequestRecordRepository
                            .findById(idempotencyKey)
                            .orElseThrow(
                                    () ->
                                            new DuplicateRequestException(
                                                    "The idempotency key is already in use."));
            if (!existingRecord.getRequestHash().equals(requestHash)) {
                throw new DuplicateRequestException(
                        "The idempotency key is already associated with a different request.");
            }
            if (existingRecord.getBookingId() == null) {
                throw new DuplicateRequestException(
                        "The request is already being processed for this idempotency key.");
            }

            Booking existingBooking =
                    bookingRepository
                            .findById(existingRecord.getBookingId())
                            .orElseThrow(
                                    () ->
                                            new DuplicateRequestException(
                                                    "The existing booking could not be loaded."));
            return Optional.of(toResponse(existingBooking));
        }
    }

    private String requestHash(CreateBookingRequest request) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes =
                    digest.digest(
                            (request.concertId()
                                            + ":"
                                            + request.ticketTypeId()
                                            + ":"
                                            + request.quantity())
                                    .getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available.", ex);
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getStatus(),
                booking.getConcertId(),
                booking.getTicketTypeId(),
                booking.getQuantity(),
                booking.getCreatedAt());
    }
}
