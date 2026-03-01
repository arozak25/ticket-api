package dev.arozaakk.ticketapi.repository;

import dev.arozaakk.ticketapi.entity.ConcertInventory;
import dev.arozaakk.ticketapi.entity.ConcertInventoryId;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConcertInventoryRepository extends JpaRepository<ConcertInventory, ConcertInventoryId> {

    Optional<ConcertInventory> findByConcertIdAndTicketTypeId(Long concertId, Long ticketTypeId);

    @Modifying
    @Query(
            value =
                    """
                    UPDATE concert_inventory
                    SET remaining = remaining - :quantity, updated_at = :updatedAt
                    WHERE concert_id = :concertId
                      AND ticket_type_id = :ticketTypeId
                      AND remaining >= :quantity
                    """,
            nativeQuery = true)
    int decrementIfEnough(
            @Param("concertId") Long concertId,
            @Param("ticketTypeId") Long ticketTypeId,
            @Param("quantity") int quantity,
            @Param("updatedAt") Instant updatedAt);
}
