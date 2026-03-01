package dev.arozaakk.ticketapi.controller;

import dev.arozaakk.ticketapi.dto.AvailabilityResponse;
import dev.arozaakk.ticketapi.dto.ConcertDetailResponse;
import dev.arozaakk.ticketapi.dto.ConcertSearch;
import dev.arozaakk.ticketapi.dto.ConcertSummaryResponse;
import dev.arozaakk.ticketapi.dto.PageResponse;
import dev.arozaakk.ticketapi.model.resource.ConcertResource;
import dev.arozaakk.ticketapi.service.ConcertService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
public class ConcertController implements ConcertResource {

    private final ConcertService concertService;

    @Override
    public PageResponse<ConcertSummaryResponse> searchConcerts(
            String keyword, String city, LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        return concertService.search(new ConcertSearch(keyword, city, dateFrom, dateTo), pageable);
    }

    @Override
    public ConcertDetailResponse getConcert(Long concertId) {
        return concertService.getConcert(concertId);
    }

    @Override
    public AvailabilityResponse getAvailability(Long concertId, Long ticketTypeId) {
        return concertService.getAvailability(concertId, ticketTypeId);
    }
}
