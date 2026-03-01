package dev.arozaakk.ticketapi.repository;

import dev.arozaakk.ticketapi.entity.BookingRequestRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRequestRecordRepository extends JpaRepository<BookingRequestRecord, String> {}
