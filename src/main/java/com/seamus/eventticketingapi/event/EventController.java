package com.seamus.eventticketingapi.event;

import com.seamus.eventticketingapi.event.dto.CreateEventRequest;
import com.seamus.eventticketingapi.event.dto.EventPageResponse;
import com.seamus.eventticketingapi.event.dto.EventResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/{id}")
    public EventResponse getById(@PathVariable Long id) {
        return eventService.getById(id);
    }

    @GetMapping
    public EventPageResponse getAll(
            Pageable pageable,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso =  DateTimeFormat.ISO.DATE) LocalDate startsFrom,
            @RequestParam(required = false) @DateTimeFormat(iso =  DateTimeFormat.ISO.DATE) LocalDate startsTo) {
        return eventService.getAll(pageable, city, startsFrom, startsTo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // method returns void but Spring sends the status No_Content because of this Annotation^
    public void deleteById(@PathVariable Long id) {
        eventService.deleteById(id);
    }

    @PutMapping("/{id}")
    public EventResponse updateById(@PathVariable Long id, @Valid @RequestBody CreateEventRequest request) {
        return eventService.update(id, request);
    }

    // Return ResponseEntity here to control the whole HTTP response (status code, headers, body)
    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
        EventResponse eventResponse = eventService.create(request);
        URI location = URI.create("/api/events/" + eventResponse.id());
        // builds the url that holds new object to give back to client
        //ResponseEntity.create starts new response with 201, puts location in location header and adds body
        return ResponseEntity.created(location).body(eventResponse);
    }
}
