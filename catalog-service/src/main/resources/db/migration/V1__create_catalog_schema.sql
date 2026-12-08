-- Catalog schema, version 1: destinations and the tours sold for them.
-- Applied migrations are immutable (Flyway verifies their checksums):
-- any later change to the schema goes into a new V2__..., V3__... file.

create table destination (
    id          bigint generated always as identity primary key,
    country     varchar(100) not null,
    city        varchar(100) not null,
    description text,
    constraint uq_destination_country_city unique (country, city)
);

create table tour (
    id              bigint generated always as identity primary key,
    destination_id  bigint        not null references destination (id),
    title           varchar(200)  not null,
    description     text,
    start_date      date          not null,
    end_date        date          not null,
    price           numeric(10,2) not null,
    total_seats     integer       not null,
    available_seats integer       not null,
    -- Optimistic locking counter; the booking service relies on it to avoid
    -- selling the same seat twice when two requests race.
    version         bigint        not null default 0,
    -- Invariants are enforced by the database as the last line of defence,
    -- in addition to request validation in the application.
    constraint ck_tour_dates check (end_date >= start_date),
    constraint ck_tour_price check (price > 0),
    constraint ck_tour_seats check (
        total_seats > 0 and available_seats >= 0 and available_seats <= total_seats
    )
);

-- PostgreSQL does not index foreign key columns automatically.
create index idx_tour_destination_id on tour (destination_id);
create index idx_tour_start_date on tour (start_date);
