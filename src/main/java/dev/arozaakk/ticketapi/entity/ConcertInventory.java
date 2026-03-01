package dev.arozaakk.ticketapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "concert_inventory")
@IdClass(ConcertInventoryId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcertInventory {

    @Id
    @Column(name = "concert_id", nullable = false)
    private Long concertId;

    @Id
    @Column(name = "ticket_type_id", nullable = false)
    private Long ticketTypeId;

    @Column(nullable = false)
    private Integer remaining;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
