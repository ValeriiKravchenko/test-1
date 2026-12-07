# Travel Agency Platform

A portfolio project: a travel agency backend built with Java 21, Spring Boot 4 and Spring AI.
Customers browse tours, hold and book seats, pay, and get notifications. An AI assistant
answers questions about destinations and helps pick a tour.

> Status: early development.

## Planned stack

Java 21, Spring Boot 4.1, Spring AI 2.0, PostgreSQL (pgvector), Redis, Apache Kafka,
Keycloak (OAuth2/JWT), Testcontainers, Docker, Kubernetes, Terraform, AWS, GitHub Actions.

## Repository layout

| Path | Purpose |
|---|---|
| `docker-compose.yml` | Local infrastructure (PostgreSQL for now) |
| `infra/` | Infrastructure configuration and init scripts |
| `docs/adr/` | Architecture decision records |
| `scripts/` | Helper scripts |

Services are added incrementally, one small commit at a time.

## Prerequisites

Java 21, Docker with Compose, Git. Run `./scripts/check-env.sh` to verify your setup.

## Quick start

```bash
docker compose up -d     # start local infrastructure
docker compose ps        # wait until the postgres service is "healthy"
docker compose down      # stop (data is kept); add -v to also delete data
```
