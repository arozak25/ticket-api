package dev.arozaakk.ticketapi.service;

import dev.arozaakk.ticketapi.dto.AvailabilityResponse;
import dev.arozaakk.ticketapi.dto.ConcertDetailResponse;
import dev.arozaakk.ticketapi.dto.ConcertSearch;
import dev.arozaakk.ticketapi.dto.ConcertSummaryResponse;
import dev.arozaakk.ticketapi.dto.PageResponse;
import dev.arozaakk.ticketapi.dto.TicketTypeResponse;
import dev.arozaakk.ticketapi.entity.Concert;
import dev.arozaakk.ticketapi.entity.ConcertInventory;
import dev.arozaakk.ticketapi.entity.TicketType;
import dev.arozaakk.ticketapi.exception.ResourceNotFoundException;
import dev.arozaakk.ticketapi.repository.ConcertInventoryRepository;
import dev.arozaakk.ticketapi.repository.ConcertRepository;
import dev.arozaakk.ticketapi.repository.TicketTypeRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConcertService {

    private final ConcertRepository concertRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final ConcertInventoryRepository concertInventoryRepository;
    private final BookingWindowService bookingWindowService;

    public PageResponse<ConcertSummaryResponse> search(ConcertSearch search, Pageable pageable) {
        Page<ConcertSummaryResponse> page =
                concertRepository.findAll(buildSpecification(search), pageable)
                        .map(this::toSummary);
        return PageResponse.from(page);
    }

    public ConcertDetailResponse getConcert(Long concertId) {
        Concert concert = getConcertEntity(concertId);
        List<TicketTypeResponse> ticketTypes =
                ticketTypeRepository.findByConcertIdOrderByIdAsc(concertId).stream()
                        .map(this::toTicketType)
                        .toList();
        return new ConcertDetailResponse(
                concert.getId(),
                concert.getName(),
                concert.getCity(),
                concert.getVenue(),
                concert.getConcertStartAt(),
                concert.getSalesStartAt(),
                concert.getSalesEndAt(),
                ticketTypes);
    }

    public AvailabilityResponse getAvailability(Long concertId, Long ticketTypeId) {
        Concert concert = getConcertEntity(concertId);
        ticketTypeRepository
                .findByIdAndConcertId(ticketTypeId, concertId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket type was not found."));
        ConcertInventory inventory =
                concertInventoryRepository
                        .findByConcertIdAndTicketTypeId(concertId, ticketTypeId)
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Concert inventory was not found."));
        return new AvailabilityResponse(
                concertId,
                ticketTypeId,
                inventory.getRemaining(),
                concert.getSalesStartAt(),
                concert.getSalesEndAt(),
                bookingWindowService.currentTime());
    }

    public Concert getConcertEntity(Long concertId) {
        return concertRepository
                .findById(concertId)
                .orElseThrow(() -> new ResourceNotFoundException("Concert was not found."));
    }

    private Specification<Concert> buildSpecification(ConcertSearch search) {
        Specification<Concert> specification = (root, query, builder) -> builder.conjunction();
        Specification<Concert> keywordSpec = keywordSpecification(search.keyword());
        Specification<Concert> citySpec = citySpecification(search.city());
        Specification<Concert> fromDateSpec = fromDateSpecification(search.dateFrom());
        Specification<Concert> toDateSpec = toDateSpecification(search.dateTo());
        if (keywordSpec != null) {
            specification = specification.and(keywordSpec);
        }
        if (citySpec != null) {
            specification = specification.and(citySpec);
        }
        if (fromDateSpec != null) {
            specification = specification.and(fromDateSpec);
        }
        if (toDateSpec != null) {
            specification = specification.and(toDateSpec);
        }
        return specification;
    }

    private Specification<Concert> keywordSpecification(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, builder) ->
                builder.or(
                        builder.like(builder.lower(root.get("name")), pattern),
                        builder.like(builder.lower(root.get("venue")), pattern));
    }

    private Specification<Concert> citySpecification(String city) {
        if (!StringUtils.hasText(city)) {
            return null;
        }
        return (root, query, builder) -> builder.equal(builder.lower(root.get("city")), city.trim().toLowerCase());
    }

    private Specification<Concert> fromDateSpecification(LocalDate dateFrom) {
        if (dateFrom == null) {
            return null;
        }
        Instant start = dateFrom.atStartOfDay().toInstant(ZoneOffset.UTC);
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("concertStartAt"), start);
    }

    private Specification<Concert> toDateSpecification(LocalDate dateTo) {
        if (dateTo == null) {
            return null;
        }
        Instant endExclusive = dateTo.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return (root, query, builder) -> builder.lessThan(root.get("concertStartAt"), endExclusive);
    }

    private ConcertSummaryResponse toSummary(Concert concert) {
        return new ConcertSummaryResponse(
                concert.getId(),
                concert.getName(),
                concert.getCity(),
                concert.getVenue(),
                concert.getConcertStartAt());
    }

    private TicketTypeResponse toTicketType(TicketType ticketType) {
        return new TicketTypeResponse(ticketType.getId(), ticketType.getName(), ticketType.getPrice());
    }
}
