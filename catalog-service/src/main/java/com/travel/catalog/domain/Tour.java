package com.travel.catalog.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A tour sold for a destination, with a limited number of seats.
 * Maps to the {@code tour} table created by migration V1.
 */
@Entity
public class Tour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LAZY: do not load the destination unless it is actually used. Queries that
    // need it declare that explicitly (see TourRepository), which avoids the N+1
    // query problem without paying for the join everywhere.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    private String title;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    // BigDecimal, never double: money must not suffer binary rounding errors.
    private BigDecimal price;

    private int totalSeats;

    private  int availableSeats;

    // Optimistic locking: Hibernate adds "where version = ?" to every update and
    // increments the counter, so two concurrent updates of the same row cannot
    // silently overwrite each other. The booking service relies on this
    @Version
    private long version;

    protected Tour() {
    }

    public Tour(Destination destination, String title, String description, LocalDate startDate, LocalDate endDate, BigDecimal price, int totalSeats) {
        this.destination = destination;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
        this.totalSeats = totalSeats;
        // A new tour starts with every seat available.
        this.availableSeats = totalSeats;
    }

    public Long getId() {
        return id;
    }

    public Destination getDestination() {
        return destination;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public long getVersion() {
        return version;
    }
}
