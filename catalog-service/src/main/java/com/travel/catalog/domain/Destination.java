package com.travel.catalog.domain;

import jakarta.persistence.*;

/**
 * A place customers can travel to. Maps to the {@code destination} table
 * created by migration V1.
 */


@Entity
public class Destination {

    // The database generates the id (identity column), so it is null until the
    // entity is saved

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String city;

    private String description;

    // Required by JPA (Hibernate instantiates entities reflectively); protected
    // so that application code cannot create an invalid empty object by accident.

    protected Destination() {
    }

    public Destination(String country, String city, String description) {
        this.country = country;
        this.city = city;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getDescription() {
        return description;
    }
}
