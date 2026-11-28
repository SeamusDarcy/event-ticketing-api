package com.seamus.eventticketingapi.venue.dto;

import jakarta.validation.constraints.*;
import org.aspectj.bridge.IMessage;

public record CreateVenueRequest(
        @NotBlank(message = "name is required")
        @Size(max = 255, message = "name must be at most 255 characters")
        String name,
        @NotBlank(message = "city is required")
        @Size(max =  255, message = "city must be at most 255 characters")
        String city,
        @NotNull(message = "latitude is required")
        @DecimalMin(value = "-90.00", message = "latitude must be -90 or above")
        @DecimalMax(value = "90.00", message = "latitude must be at most 90")
        Double latitude,
        @NotNull(message = "longitude is required")
        @DecimalMin(value = "-180.00", message = "longitude must be -180 or above")
        @DecimalMax(value = "180.00", message = "longitude must be at most 180")
        Double longitude) {
}
