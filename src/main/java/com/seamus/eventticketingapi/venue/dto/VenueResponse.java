package com.seamus.eventticketingapi.venue.dto;

public record VenueResponse(
        Long id,
        String name,
        String city,
        double latitude,
        double longitude) {
}
