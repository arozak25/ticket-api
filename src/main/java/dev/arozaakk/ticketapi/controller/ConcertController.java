package dev.arozaakk.ticketapi.controller;

import dev.arozaakk.ticketapi.dto.AvailabilityResponse;
import dev.arozaakk.ticketapi.dto.ConcertDetailResponse;
import dev.arozaakk.ticketapi.dto.ConcertSearch;
import dev.arozaakk.ticketapi.dto.ConcertSummaryResponse;
import dev.arozaakk.ticketapi.dto.PageResponse;
import dev.arozaakk.ticketapi.service.ConcertService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/concerts")
@RequiredArgsConstructor
public class ConcertController {

    private final ConcertService concertService;

    @GetMapping
    public PageResponse<ConcertSummaryResponse> searchConcerts(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dateTo,
            @ParameterObject @PageableDefault(size = 20, sort = "concertStartAt") Pageable pageable) {
        return concertService.search(new ConcertSearch(keyword, city, dateFrom, dateTo), pageable);
    }

    @GetMapping("/{concertId}")
    public ConcertDetailResponse getConcert(@PathVariable Long concertId) {
        return concertService.getConcert(concertId);
    }

    @GetMapping("/{concertId}/availability")
    public AvailabilityResponse getAvailability(
            @PathVariable Long concertId, @RequestParam Long ticketTypeId) {
        return concertService.getAvailability(concertId, ticketTypeId);
    }
}
