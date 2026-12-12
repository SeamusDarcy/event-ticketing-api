package com.seamus.eventticketingapi.event;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;


public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findByVenueCityIgnoreCaseAndStartsAtGreaterThanEqualAndStartsAtLessThan(
            String city,
             Instant from,
             Instant toExclusive,
             Pageable pageable);

    Page<Event> findByStartsAtGreaterThanEqualAndStartsAtLessThan(
            Instant from,
            Instant toExclusive,
            Pageable pageable);
}
