package com.seamus.eventticketingapi.event;

import com.seamus.eventticketingapi.event.dto.CreateEventRequest;
import com.seamus.eventticketingapi.event.dto.EventPageResponse;
import com.seamus.eventticketingapi.event.dto.EventResponse;
import com.seamus.eventticketingapi.venue.VenueService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;


@Service
public class EventService {
    private final EventRepository eventRepository;
    private final VenueService venueService;

    public EventService(EventRepository eventRepository, VenueService venueService) {
        this.eventRepository = eventRepository;
        this.venueService = venueService;
    }

    public EventResponse create(CreateEventRequest createEventRequest) {
        Event event = new Event(
                createEventRequest.name(),
                venueService.entityGetById(createEventRequest.venueId()),
                createEventRequest.startsAt(),
                createEventRequest.capacity(),
                createEventRequest.priceCents());

        return eventToResponse(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public EventResponse getById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
        return eventToResponse(event);
    }

    @Transactional(readOnly = true)
    public EventPageResponse getAll(Pageable pageable, String city, LocalDate startsFrom, LocalDate startsTo){
        Pageable newPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id")));
        Page<Event> page;
        if (!StringUtils.hasText(city)){
            page = eventRepository.findAll(newPageable);
        } else {
            page = eventRepository.findByVenueCityIgnoreCase(city, newPageable);
        }
        Page<EventResponse> pageResponse =  page.map(this::eventToResponse);
        return new EventPageResponse(
                pageResponse.getContent(),
                pageResponse.getNumber(),
                pageResponse.getSize(),
                pageResponse.getTotalElements(),
                pageResponse.getTotalPages()
        );
    }

    @Transactional
    public EventResponse update(Long id, CreateEventRequest createEventRequest) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
        event.update(
                createEventRequest.name(),
                venueService.entityGetById(createEventRequest.venueId()),
                createEventRequest.startsAt(),
                createEventRequest.capacity(),
                createEventRequest.priceCents()
        );
        return eventToResponse(event);
    }

    public void deleteById(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new EventNotFoundException(id);
        }
        eventRepository.deleteById(id);
    }

    private EventResponse eventToResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getVenue().getId(),
                event.getStartsAt(),
                event.getCapacity(),
                event.getRemaining(),
                event.getPriceCents());
    }
}
