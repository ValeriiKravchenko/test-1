package com.travel.catalog.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDestinationRequest(
    @NotBlank @Size(max = 100) String country,
    @NotBlank @Size(max = 100) String city,
    String description
) {
}
