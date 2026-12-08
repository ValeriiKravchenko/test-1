package com.travel.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies the Flyway migration against a real PostgreSQL (Testcontainers).
 * Plain JDBC is used on purpose: these tests check the database schema itself,
 * independently of the JPA entities.
 *
 * Each test runs in a transaction that is rolled back afterwards, so tests do
 * not see each other's data.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogSchemaTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void migrationCreatesCatalogTables() {
        List<String> tables = jdbc.queryForList(
            "select table_name from information_schema.tables "
                + "where table_schema = 'public' and table_name in ('destination', 'tour')",
            String.class);

        assertThat(tables).containsExactlyInAnyOrder("destination", "tour");
    }

    @Test
    void acceptsValidTourAndStartsAtVersionZero() {
        long destinationId = insertDestination("Turkey", "Antalya");

        insertTour(destinationId, LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 8), 20, 20);

        Long version = jdbc.queryForObject(
            "select version from tour where destination_id = ?", Long.class, destinationId);
        assertThat(version).isZero();
    }

    @Test
    void rejectsDuplicateDestination() {
        insertDestination("Italy", "Rome");

        assertThatThrownBy(() -> insertDestination("Italy", "Rome"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsTourEndingBeforeItStarts() {
        long destinationId = insertDestination("Greece", "Athens");

        assertThatThrownBy(() ->
            insertTour(destinationId, LocalDate.of(2027, 3, 8), LocalDate.of(2027, 3, 1), 10, 10))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsMoreAvailableSeatsThanTotal() {
        long destinationId = insertDestination("Spain", "Barcelona");

        assertThatThrownBy(() ->
            insertTour(destinationId, LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 8), 10, 11))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    private long insertDestination(String country, String city) {
        Long id = jdbc.queryForObject(
            "insert into destination (country, city) values (?, ?) returning id",
            Long.class, country, city);
        return id;
    }

    private void insertTour(long destinationId, LocalDate start, LocalDate end,
                            int totalSeats, int availableSeats) {
        jdbc.update(
            "insert into tour (destination_id, title, start_date, end_date, price, "
                + "total_seats, available_seats) values (?, ?, ?, ?, ?, ?, ?)",
            destinationId, "Test tour", start, end, new BigDecimal("1200.00"),
            totalSeats, availableSeats);
    }
}
