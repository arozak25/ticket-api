package dev.arozaakk.ticketapi.repository;

import dev.arozaakk.ticketapi.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ConcertRepository
        extends JpaRepository<Concert, Long>, JpaSpecificationExecutor<Concert> {}
