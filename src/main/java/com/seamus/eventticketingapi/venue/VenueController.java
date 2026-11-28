package com.seamus.eventticketingapi.venue;

import com.seamus.eventticketingapi.venue.dto.CreateVenueRequest;
import com.seamus.eventticketingapi.venue.dto.VenueResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {
    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping("/{id}")
    public VenueResponse getById(@PathVariable Long id) {
        return venueService.getById(id);
    }

    // Return ResponseEntity here to control the whole HTTP response (status code, headers, body)
    @PostMapping
    public ResponseEntity<VenueResponse> create(@Valid @RequestBody CreateVenueRequest request) {
        VenueResponse venueResponse = venueService.create(request);
        URI location = URI.create("/api/venues/" + venueResponse.id());
        return ResponseEntity.created(location).body(venueResponse);
    }

    @GetMapping
    public List<VenueResponse> getAll() {
        return venueService.getAll();
    }
}
