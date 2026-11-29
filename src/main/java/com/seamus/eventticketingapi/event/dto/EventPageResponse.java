package com.seamus.eventticketingapi.event.dto;

import java.util.List;

public record EventPageResponse(
        List<EventResponse> content, // events to show
        int page, //current page
        int size, // shows the page size used
        long totalElements, // Total events across all pages
        int totalPages ) {
}
