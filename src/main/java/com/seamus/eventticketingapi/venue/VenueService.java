package com.seamus.eventticketingapi.venue;

import com.seamus.eventticketingapi.venue.dto.CreateVenueRequest;
import com.seamus.eventticketingapi.venue.dto.VenueResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VenueService {
    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    public Venue entityGetById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new VenueNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public VenueResponse getById(Long id) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new VenueNotFoundException(id));
        return venueToResponse(venue);
    }

    public VenueResponse create(CreateVenueRequest createVenueRequest) {
        Venue venue = new Venue(
                createVenueRequest.name(),
                createVenueRequest.city(),
                createVenueRequest.latitude(),
                createVenueRequest.longitude()
        );
        return venueToResponse(venueRepository.save(venue));
    }

    // .map(this::venueToResponse) transforms each venue in the stream into a response
    // shorthand for venue -> this.venueToResponse(venue)
    @Transactional(readOnly = true)
    public List<VenueResponse> getAll() {
        return venueRepository.findAll().stream()
                .map(this::venueToResponse)
                .toList();
    }

    private VenueResponse venueToResponse(Venue venue) {
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getCity(),
                venue.getLatitude(),
                venue.getLongitude()
        );
    }
}
