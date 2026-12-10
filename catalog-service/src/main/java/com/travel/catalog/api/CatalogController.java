package com.travel.catalog.api;

import com.travel.catalog.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @PostMapping("/destinations")
    @ResponseStatus(HttpStatus.CREATED)
    public DestinationResponse createDestination(@Valid @RequestBody CreateDestinationRequest request) {
        return service.createDestination(request);
    }

    @PostMapping("/tours")
    @ResponseStatus(HttpStatus.CREATED)
    public TourResponse createTour(@Valid @RequestBody CreateTourRequest request) {
        return service.createTour(request);
    }

    @GetMapping("/tours")
    public List<TourResponse> findTours(@RequestParam(required = false) String city) {
        return service.findTours(city);
    }

    @GetMapping("/tours/{id}")
    public TourResponse getTour(@PathVariable Long id) {
        return service.getTour(id);
    }
}
