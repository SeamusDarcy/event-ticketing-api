package com.seamus.eventticketingapi.event;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;



public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findByVenueCityIgnoreCase(String city, Pageable pageable);

}
