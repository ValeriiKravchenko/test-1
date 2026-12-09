package com.travel.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.travel.catalog.domain.Destination;
import com.travel.catalog.domain.DestinationRepository;
import com.travel.catalog.domain.Tour;
import com.travel.catalog.domain.TourRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/**
 * Checks the JPA mapping against the real schema. Starting the application
 * context already runs Hibernate's schema validation (ddl-auto=validate), so a
 * mapping that disagrees with the Flyway migration fails every test in this class.
 *
 * Each test is rolled back afterwards. flushAndClear() forces the data to be
 * written to the database and discards the persistence context, so that the
 * following read really goes to the database instead of returning a cached object.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogRepositoriesTest {

    @Autowired
    DestinationRepository destinations;

    @Autowired
    TourRepository tours;

    @Autowired
    EntityManager entityManager;

    @Test
    void savedTourIsLoadedBackWithAllFields() {
        Destination antalya = destinations.save(new Destination("Turkey", "Antalya", "Sea and sun"));
        Tour saved = tours.save(newTour(antalya, "Week in Antalya"));
        flushAndClear();

        Tour loaded = tours.findById(saved.getId()).orElseThrow();

        assertThat(loaded.getTitle()).isEqualTo("Week in Antalya");
        assertThat(loaded.getStartDate()).isEqualTo(LocalDate.of(2027, 3, 1));
        assertThat(loaded.getEndDate()).isEqualTo(LocalDate.of(2027, 3, 8));
        assertThat(loaded.getPrice()).isEqualByComparingTo("1200.00");
        assertThat(loaded.getTotalSeats()).isEqualTo(20);
        assertThat(loaded.getAvailableSeats()).isEqualTo(20);
        assertThat(loaded.getVersion()).isZero();
        assertThat(loaded.getDestination().getCity()).isEqualTo("Antalya");
    }

    @Test
    void findsToursByCityIgnoringCase() {
        Destination rome = destinations.save(new Destination("Italy", "Rome", null));
        Destination paris = destinations.save(new Destination("France", "Paris", null));
        tours.save(newTour(rome, "Rome weekend"));
        tours.save(newTour(paris, "Paris weekend"));
        flushAndClear();

        List<Tour> found = tours.findByDestinationCityIgnoreCase("rOmE");

        assertThat(found).extracting(Tour::getTitle).containsExactly("Rome weekend");
    }

    @Test
    void entityGraphLoadsDestinationTogetherWithTour() {
        Destination athens = destinations.save(new Destination("Greece", "Athens", null));
        Tour saved = tours.save(newTour(athens, "Athens classics"));
        flushAndClear();

        Tour loaded = tours.findById(saved.getId()).orElseThrow();

        assertThat(Hibernate.isInitialized(loaded.getDestination())).isTrue();
    }

    @Test
    void withoutEntityGraphDestinationIsLoadedLazily() {
        Destination madrid = destinations.save(new Destination("Spain", "Madrid", null));
        Tour saved = tours.save(newTour(madrid, "Madrid highlights"));
        flushAndClear();

        // EntityManager.find() uses the default fetch plan: a LAZY association
        // stays an uninitialized proxy until somebody touches it.
        Tour loaded = entityManager.find(Tour.class, saved.getId());

        assertThat(Hibernate.isInitialized(loaded.getDestination())).isFalse();
    }

    private static Tour newTour(Destination destination, String title) {
        return new Tour(destination, title, null,
            LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 8),
            new BigDecimal("1200.00"), 20);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
