# Ice Hockey Manager

## Description

This is ahockey management system where multiple users can manage their own teams based on real European hockey clubs. The system allows managers to build rosters by signing and releasing players from a shared pool of free agents while managing team budgets and player attributes. It also includes match scheduling and simulation, team and player statistics, championship standings, and basic administrative features for managing players and league settings.


## Tech Stack

- **Java 25** / **Spring Boot 4.0.5**
- **Spring Data JPA** (Hibernate) with **H2** in-memory database (`spring.jpa.hibernate.ddl-auto=none`)
- **Liquibase** for database schema migrations
- **Spring Authorization Server** — custom OAuth2 authorization server in the `user` service; other services validate JWTs via JWKS
- **Apache Artemis** — asynchronous messaging between services
- **SpringDoc OpenAPI** — Swagger UI on each service (`/swagger-ui.html`)
- **Prometheus** + **Grafana** — observability and dashboards
- **Maven** multi-module build with Maven Wrapper (`./mvnw`)
- **JaCoCo** for test coverage
- **Docker & Docker Compose**

## Running with Docker

The simplest way to run the full stack. All services, Artemis, Prometheus, and Grafana start together.

### Prerequisites

- Docker
- Docker Compose

### Start all services

```bash
docker compose up --build
```

### Service ports

| Service             | URL                     |
| ------------------- | ----------------------- |
| Core                | `http://localhost:8080` |
| User (auth server)  | `http://localhost:8090` |
| History             | `http://localhost:8082` |
| Notification        | `http://localhost:8083` |
| Artemis broker      | `tcp://localhost:61616` |
| Artemis web console | `http://localhost:8161` |
| Prometheus          | `http://localhost:9090` |
| Grafana dashboard   | `http://localhost:3000` |

Swagger UI is available at `/swagger-ui.html` on each service.

## Running manually

Build all modules from the project root:

```bash
./mvnw clean install
```

Run a service from its module directory, e.g. `core`:

```bash
cd core
../mvnw spring-boot:run
```

Each service requires the Artemis broker to be reachable. Start it via Docker Compose before running services locally:

```bash
docker compose up artemis
```

The `user` service acts as the OAuth2 authorization server and must be running before other services can validate tokens. Start it first when running manually.

## Authentication

The `user` service is a Spring Authorization Server. Obtain a token via the OAuth2 authorization code flow:

1. Open Swagger UI on any service (`/swagger-ui.html`) — clicking **Authorize** initiates the flow.
2. Log in with one of the seeded accounts:

| Username           | Password   | Role    | Team            |
| ------------------ | ---------- | ------- | --------------- |
| `admin`            | `password` | ADMIN   | —               |
| `manager_sparta`   | `password` | MANAGER | HC Sparta Praha |
| `manager_frolunda` | `password` | MANAGER | Frölunda HC     |

3. Use the returned Bearer token in subsequent requests.

## Architecture

```
pa165-ice-hockey-manager/
├── common/       # Shared exception handling, events, and common types
├── core/         # League, match, player, team, and transfer logic
├── history/      # Analytical store of team match results and statistics
├── notification/ # Event-driven notifications
└── user/         # User accounts, authentication, and OAuth2 authorization server
```

### Use Case Diagram

<img src="docs/use_case.png" alt="Use case diagram" />

### DTO Class Diagram

<img src="docs/dto-class-diagram.png" alt="DTO Class Diagram" width="670"/>

## Modules

### common

Shared library included as a dependency by all services. Contains global exception handling types, shared event contracts (e.g. `MatchFinishedEvent`), queue name constants (`Queues`), and any types genuinely needed across module boundaries.

### core

Manages the core domain: leagues, teams, players, matches, and transfers.

- league lifecycle and standings
- player management and rating
- team roster management
- match scheduling and result recording
- transfer operations with budget and salary-cap enforcement
- publishes `MatchFinishedEvent` to `match.finished` after a match result is recorded

### history

Analytical store of team match results. Subscribes to the `match.finished` queue and persists one `TeamMatchRecord` per team per match. Exposes read-only REST endpoints for:

- full match history per team (`GET /api/history/teams/{teamId}/matches`)
- head-to-head records (`GET /api/history/teams/{teamId}/matches/vs/{opponentId}`)
- per-league records (`GET /api/history/teams/{teamId}/matches/league/{leagueId}`)
- latest match record (`GET /api/history/teams/{teamId}/matches/latest`)
- aggregated stats (overall, per-league, head-to-head) under `/api/history/teams/{teamId}/stats/**`

### notification

Event-driven notification service. Subscribes to Artemis queues and persists notifications for relevant domain events:

- transfer completed (`transfer.completed`)
- player released (`player.released`)
- match result (`match.result`)

Exposes REST endpoints for retrieving notifications per user (`GET /api/notifications`).

### user

Manages user accounts and acts as the OAuth2 authorization server using Spring Authorization Server.

- BCrypt-hashed passwords with role-based access (`ADMIN` / `MANAGER`)
- issues signed JWTs with `userId` and `role` claims consumed by all other services
- exposes user management endpoints (`GET/PUT/DELETE /api/users`)

## Monitoring

Each service exposes the following actuator endpoints:

- `/actuator/health`
- `/actuator/metrics`
- `/actuator/prometheus`

Prometheus is configured automatically from [`monitoring/prometheus/prometheus.yml`](./monitoring/prometheus/prometheus.yml) and scrapes all four services as well as itself.

Grafana is provisioned from the checked-in files under [`monitoring/grafana`](./monitoring/grafana) so the `Ice Hockey Manager Overview` dashboard is available on every `docker compose up --build` run without manual setup. Anonymous read-only access is enabled for local development.

## Load testing

### Scenario & Goals

The load test simulates a realistic match day scenario where managers and system administrators are actively managing teams, players, and matches. The test mixes high-frequency read operations (player/team queries) with write-heavy operations (player creation, team roster management, match scheduling, and result recording). The primary goals are to: (1) validate that Core and History services can handle concurrent requests during peak usage windows, (2) identify performance bottlenecks in the async event pipeline, particularly when the History service processes high volumes of `MatchFinishedEvent` messages, and (3) measure response times and throughput under realistic load patterns.

**Expected Results:** With 50-100 concurrent users over 5-10 minutes, you should observe baseline response times of 50-200ms for read operations and 100-300ms for write operations. The system should maintain >95% success rate under these conditions.

### Running the test

Install locust:

```bash
pip install locust
```

Run the script from the project root:

```bash
python -m locust -f load-testing/locust_test.py
```

The script will prompt for a Bearer token. Obtain one via the Swagger UI on the `user` service (`http://localhost:8090/swagger-ui.html`) using the authorization code flow.

## Demonstration

Video showcasing the application can be found at: https://www.dropbox.com/scl/fi/wq536dzvii0eg57m3cl2b/showcase.mp4?rlkey=amn5jn6unhm9o0g04np97z0k0&st=g0awq9rc&dl=0

The project presentation slides are available at [docs/presentation.pdf](docs/presentation.pdf).

## AI Assistance

Parts of this project were developed with the help of AI coding assistants (Claude). All generated code was reviewed and integrated by the team.
