package dev.arozaakk.ticketapi.repository;

import dev.arozaakk.ticketapi.entity.TicketType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketTypeRepository extends JpaRepository<TicketType, Long> {

    List<TicketType> findByConcertIdOrderByIdAsc(Long concertId);

    Optional<TicketType> findByIdAndConcertId(Long id, Long concertId);
}
