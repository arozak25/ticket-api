package dev.arozaakk.ticketapi.model.resource;

import dev.arozaakk.ticketapi.dto.AvailabilityResponse;
import dev.arozaakk.ticketapi.dto.ConcertDetailResponse;
import dev.arozaakk.ticketapi.dto.ConcertSummaryResponse;
import dev.arozaakk.ticketapi.dto.PageResponse;
import java.time.LocalDate;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping(ConcertResource.PATH)
public interface ConcertResource {
    String PATH = "/v1/concerts";

    @RequestMapping(method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    PageResponse<ConcertSummaryResponse> searchConcerts(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(name = "city", required = false) String city,
            @RequestParam(name = "dateFrom", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dateFrom,
            @RequestParam(name = "dateTo", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dateTo,
            @ParameterObject @PageableDefault(size = 20, sort = "concertStartAt") Pageable pageable);

    @RequestMapping(value = "/{concertId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    ConcertDetailResponse getConcert(@PathVariable("concertId") Long concertId);

    @RequestMapping(
            value = "/{concertId}/availability",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    AvailabilityResponse getAvailability(
            @PathVariable("concertId") Long concertId,
            @RequestParam("ticketTypeId") Long ticketTypeId);
}
