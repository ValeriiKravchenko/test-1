package com.travel.catalog.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TourResponse(
    Long id,
    Long destinationId,
    String country,
    String city,
    String title,
    String description,
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal price,
    int totalSeats,
    int availableSeats
) {
}
