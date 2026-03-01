package dev.arozaakk.ticketapi.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ConcertInventoryId implements Serializable {

    private Long concertId;
    private Long ticketTypeId;
}
