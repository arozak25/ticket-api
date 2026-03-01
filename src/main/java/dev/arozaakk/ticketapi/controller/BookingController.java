package dev.arozaakk.ticketapi.controller;

import dev.arozaakk.ticketapi.dto.BookingResponse;
import dev.arozaakk.ticketapi.dto.CreateBookingRequest;
import dev.arozaakk.ticketapi.model.resource.BookingResource;
import dev.arozaakk.ticketapi.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
public class BookingController implements BookingResource {

    private final BookingService bookingService;

    @Override
    public BookingResponse createBooking(
            String idempotencyKey, CreateBookingRequest request) {
        return bookingService.createBooking(idempotencyKey, request);
    }

    @Override
    public BookingResponse getBooking(Long bookingId) {
        return bookingService.getBooking(bookingId);
    }
}
