# Seatly — Movie Ticket Booking Backend

Seatly is a RESTful backend for a movie-ticket booking platform. It models the core booking workflow: users discover movies and theatres, browse scheduled shows, reserve seats, and manage their bookings. Administrative operations are protected by role-based authorization.

The project is built with Java 25, Spring Boot 4, Spring Data JPA, Spring Security, JWT, and PostgreSQL.

## Core capabilities

- **Authentication and authorization:** user registration and login, BCrypt password hashing, stateless JWT authentication, and role-based access for users and administrators.
- **Movie catalogue:** create, update, retrieve, and delete movies; search movies through database queries; and retrieve paginated search results.
- **Theatre management:** retrieve theatres, look up theatres by location, and perform administrator-controlled management operations.
- **Show scheduling:** create, update, and remove shows, with validation around schedule conflicts.
- **Booking lifecycle:** create pending bookings, confirm or cancel bookings, and retrieve bookings for the authenticated user.
- **Seat-conflict prevention:** normalize requested seat identifiers, reject duplicate selections, check existing active reservations, and serialize booking creation around the show to reduce concurrent double-booking.
- **Reservation holds:** pending bookings have a 10-minute hold. A scheduled task expires stale pending bookings; confirmation also checks the hold deadline.
- **Business-rule enforcement:** validate show dates, available theatre capacity, booking ownership, booking status transitions, and the cancellation cutoff.
- **API error handling and validation:** request DTO validation and centralized handling for common API errors.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4 |
| API | Spring MVC / REST |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Security | Spring Security, JWT (JJWT), BCrypt |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Testing | JUnit, Spring Boot test support |

## API overview

All endpoints use JSON unless otherwise noted.

| Area | Method | Endpoint | Access |
|---|---|---|---|
| Authentication | POST | `/auth/register` | Public |
| Authentication | POST | `/auth/login` | Public |
| Movies | GET | `/api/movies` | Public |
| Movies | GET | `/api/movies/search?search={term}` | Public |
| Movies | GET | `/api/movies/page?page=0&size=10&search={term}` | Public |
| Movies | POST / PUT / DELETE | `/api/movies` and `/api/movies/{id}` | Admin |
| Theatres | GET | `/api/theatres`, `/api/theatres/{id}`, `/api/theatres/location` | Public |
| Theatres | POST / PUT / DELETE | `/api/theatres` and `/api/theatres/{id}` | Admin |
| Shows | GET | `/api/shows` | Public |
| Shows | POST / PUT / DELETE | `/api/shows` and `/api/shows/{id}` | Admin |
| Bookings | POST | `/api/booking` | User |
| Bookings | GET | `/api/booking/my` | User |
| Bookings | PATCH | `/api/booking/{id}/cancel` | Booking owner or Admin |
| Bookings | PATCH | `/api/booking/{id}/confirm` | Admin |
| Bookings | GET | `/api/booking`, `/api/booking/{status}` | Admin |

Protected endpoints require a valid bearer token:

```http
Authorization: Bearer <jwt>
```

## Booking rules

1. A user selects a show and one or more seat identifiers.
2. The API normalizes seat identifiers and rejects blank or duplicate selections.
3. The service checks the show's active pending and confirmed bookings for seat conflicts and capacity.
4. A successful reservation is created with `PENDING` status and a 10-minute hold.
5. An administrator can confirm a pending booking before the hold expires.
6. Pending bookings that pass the hold deadline are marked `EXPIRED`.
7. A booking can be cancelled by its owner or an administrator, subject to its status and the two-hour pre-show cancellation cutoff.

The booking flow uses transactional service methods and pessimistic database locks around critical show and booking updates. This is intended to protect state transitions and reduce race conditions; PostgreSQL concurrency behavior still needs to be verified with integration tests.

## Run locally

### Prerequisites

- JDK 25
- Maven
- PostgreSQL

### 1. Create a database

Create a PostgreSQL database for the application, for example:

```sql
CREATE DATABASE seatly;
```

### 2. Configure the application

Set the PostgreSQL connection details and the JWT signing secret in the application's local configuration. Keep credentials and signing secrets out of source control.

### 3. Start the application

From the project root:

```bash
mvn spring-boot:run
```

The API will be available at the host and port configured by the Spring Boot application.

### 4. Run tests

```bash
mvn clean test
```

## Project structure

The application follows a layered Spring Boot structure:

- `controller` — REST endpoints and HTTP request/response handling.
- `dto` — request validation and response models.
- `entity` — JPA domain entities and booking status values.
- `repository` — Spring Data repositories and database queries.
- `service` — business rules, booking workflows, and transaction boundaries.
- `config` — security and application configuration.
- `exception` — centralized API exception handling.

## Current scope and limitations

- This repository focuses on the backend API; it does not include a customer-facing frontend.
- Payment processing and payment-provider integration are not implemented.
- The current booking model stores selected seat identifiers and checks conflicts against active bookings; it is not a separate physical seat-inventory or seat-map management system.
- Movie search is database-backed and paginated, while several other collection endpoints currently return lists without pagination.
- Automated integration and concurrency coverage against PostgreSQL remains an important verification task.

## Engineering focus

Seatly is designed as a practical backend engineering project, with emphasis on REST API design, layered architecture, persistence, authentication, authorization, transactional workflows, validation, and data integrity. The booking lifecycle provides a concrete domain for reasoning about concurrent requests and state transitions.
