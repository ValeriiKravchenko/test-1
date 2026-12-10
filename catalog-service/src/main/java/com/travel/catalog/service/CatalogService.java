package com.travel.catalog.service;

import com.travel.catalog.api.CreateDestinationRequest;
import com.travel.catalog.api.CreateTourRequest;
import com.travel.catalog.api.DestinationResponse;
import com.travel.catalog.api.TourResponse;
import com.travel.catalog.domain.Destination;
import com.travel.catalog.domain.DestinationRepository;
import com.travel.catalog.domain.Tour;
import com.travel.catalog.domain.TourRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogService {

    private final DestinationRepository destinations;
    private final TourRepository tours;


    public CatalogService(DestinationRepository destinations, TourRepository tours) {
        this.destinations = destinations;
        this.tours = tours;
    }

    @Transactional
    public DestinationResponse createDestination(CreateDestinationRequest request) {
        // A duplicate (country, city) pair is rejected by the unique constraint in
        // the database; the resulting DataIntegrityViolationException is mapped to
        // HTTP 409 by the web layer. Checking first and inserting second would be
        // racy, the constraint is the only reliable guard.
        Destination saved = destinations.save(
            new Destination(request.country(), request.city(), request.description()));
        return toResponse(saved);
    }

    @Transactional
    public TourResponse createTour(CreateTourRequest request) {
        // Cross-field rule that single-field bean validation cannot express.
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        Destination destination = destinations.findById(request.destinationId())
            .orElseThrow(() -> new NotFoundException(
                "Destination " + request.destinationId() + " not found"));
        Tour saved = tours.save(new Tour(destination, request.title(), request.description(),
            request.startDate(), request.endDate(), request.price(), request.totalSeats()));
        return toResponse(saved);
    }

    // Mapping to DTOs happens inside the transaction: with open-in-view disabled
    // the Hibernate session is closed when the method returns, so nothing lazy may
    // be touched afterwards.
    @Transactional(readOnly = true)
    public List<TourResponse> findTours(String city) {
        List<Tour> found = (city == null || city.isBlank())
            ? tours.findAll()
            : tours.findByDestinationCityIgnoreCase(city.trim());
        return found.stream().map(CatalogService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TourResponse getTour(Long id) {
        return tours.findById(id)
            .map(CatalogService::toResponse)
            .orElseThrow(() -> new NotFoundException("Tour " + id + " not found"));
    }

    private static DestinationResponse toResponse(Destination destination) {
        return new DestinationResponse(destination.getId(), destination.getCountry(),
            destination.getCity(), destination.getDescription());
    }

    private static TourResponse toResponse(Tour tour) {
        Destination destination = tour.getDestination();
        return new TourResponse(tour.getId(), destination.getId(), destination.getCountry(),
            destination.getCity(), tour.getTitle(), tour.getDescription(),
            tour.getStartDate(), tour.getEndDate(), tour.getPrice(),
            tour.getTotalSeats(), tour.getAvailableSeats());
    }
}
