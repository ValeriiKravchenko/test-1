package com.travel.catalog;

import com.travel.catalog.api.CreateDestinationRequest;
import com.travel.catalog.api.CreateTourRequest;
import com.travel.catalog.api.DestinationResponse;
import com.travel.catalog.api.TourResponse;
import com.travel.catalog.domain.DestinationRepository;
import com.travel.catalog.domain.TourRepository;
import com.travel.catalog.service.CatalogService;
import com.travel.catalog.service.NotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


/**
 * Service-level tests against a real PostgreSQL.
 *
 * Unlike the repository and schema tests, this class is deliberately NOT
 * transactional: the service must manage its own transactions, and the DTO
 * mapping must work after they end (open-in-view is disabled). A test-level
 * transaction would hide exactly the problems we want to catch. The database is
 * emptied before each test instead of relying on a rollback.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CatalogServiceTest {

    @Autowired
    CatalogService service;

    @Autowired
    TourRepository tours;

    @Autowired
    DestinationRepository destinations;

    @AfterEach
    void cleanDatabase() {
        // Tours reference destinations, so they must be deleted first.
        tours.deleteAllInBatch();
        destinations.deleteAllInBatch();
    }

    @Test
    void createsTourWithAllSeatsAvailable() {
        DestinationResponse antalya = antalya();

        TourResponse tour = service.createTour(tourRequest(antalya.id(), "2027-03-01", "2027-03-08"));

        assertThat(tour.id()).isNotNull();
        assertThat(tour.city()).isEqualTo("Antalya");
        assertThat(tour.totalSeats()).isEqualTo(20);
        assertThat(tour.availableSeats()).isEqualTo(20);
    }

    @Test
    void rejectsTourEndingBeforeItStarts() {
        DestinationResponse antalya = antalya();

        assertThatThrownBy(() ->
            service.createTour(tourRequest(antalya.id(), "2027-03-08", "2027-03-01")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsTourForUnknownDestination() {
        assertThatThrownBy(() ->
            service.createTour(tourRequest(999_999L, "2027-03-01", "2027-03-08")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void rejectsDuplicateDestination() {
        antalya();

        assertThatThrownBy(this::antalya).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findsToursByCityIgnoringCaseAndSurroundingSpaces() {
        DestinationResponse antalya = antalya();
        DestinationResponse rome = service.createDestination(
            new CreateDestinationRequest("Italy", "Rome", null));
        service.createTour(tourRequest(antalya.id(), "2027-03-01", "2027-03-08"));
        service.createTour(tourRequest(rome.id(), "2027-04-01", "2027-04-05"));

        assertThat(service.findTours("  rOmE ")).extracting(TourResponse::city)
            .containsExactly("Rome");
    }

    @Test
    void returnsAllToursWhenCityIsNotGiven() {
        DestinationResponse antalya = antalya();
        service.createTour(tourRequest(antalya.id(), "2027-03-01", "2027-03-08"));
        service.createTour(tourRequest(antalya.id(), "2027-05-01", "2027-05-08"));

        assertThat(service.findTours(null)).hasSize(2);
        assertThat(service.findTours("  ")).hasSize(2);
    }

    @Test
    void throwsWhenTourDoesNotExist() {
        assertThatThrownBy(() -> service.getTour(999_999L)).isInstanceOf(NotFoundException.class);
    }

    private DestinationResponse antalya() {
        return service.createDestination(new CreateDestinationRequest("Turkey", "Antalya", "Sea"));
    }

    private static CreateTourRequest tourRequest(Long destinationId, String start, String end) {
        return new CreateTourRequest(destinationId, "Test tour", null,
            LocalDate.parse(start), LocalDate.parse(end), new BigDecimal("1200.00"), 20);
    }
}
