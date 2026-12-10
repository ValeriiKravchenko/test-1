package com.travel.catalog.api;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTourRequest(
    @NotNull Long destinationId,
    @NotBlank @Size(max = 200) String title,
    String description,
    @NotNull @FutureOrPresent LocalDate startDate,
    @NotNull LocalDate endDate,
    @NotNull @Positive BigDecimal price,
    @Min(1) int totalSeats
) {
}
