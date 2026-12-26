# Seatly — Movie Ticket Booking Backend

Seatly is a RESTful backend for a movie-ticket booking platform. It covers the core booking workflow: users discover movies and theatres, browse scheduled shows, reserve seats, and manage their bookings. Administrative operations are protected by role-based authorization.

Built with Java 25, Spring Boot 4, Spring Data JPA, Spring Security, JWT, and PostgreSQL.

## Core capabilities

- **Authentication and authorization:** user registration and login, BCrypt password hashing, stateless JWT authentication, and role-based access for users and administrators.
- **Consistent account identifiers:** usernames and email addresses are trimmed and normalized to lowercase during registration. Username lookups are case-insensitive during authentication and JWT validation.
- **Initial administrator provisioning:** an optional startup bootstrap creates the first administrator from environment-based credentials. It is disabled by default and does not create another administrator when one already exists.
- **Movie catalogue:** create, update, retrieve, and delete movies; search movies through database queries; and retrieve paginated search results.
- **Theatre management:** retrieve theatres, look up theatres by location, and perform administrator-controlled management operations. Capacity reductions are rejected when they would fall below the active reservations for any show at that theatre.
- **Show scheduling:** create, update, and remove shows, with validation around schedule conflicts. Once a show has bookings, its movie, theatre, showtime, and price cannot be changed.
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
5. An administrator can confirm a pending booking before the hold expires. The current confirmation flow is an application-level status transition; it is not connected to a payment provider.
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

### 2. Configure environment variables

The application imports an optional local `.env` file. Create it in the project root and provide your local PostgreSQL and JWT configuration:

```env
DB=postgresql
DB_PORT=5432
DB_NAME=seatly
DB_USER=your_database_user
DB_PASS=your_database_password

JWT_SECRET=your_base64_encoded_secret
JWT_EXPIRATION=86400000
```

Use a strong JWT signing secret appropriate for your environment. Do not commit `.env` or expose credentials in source control.

Hibernate is currently configured with `ddl-auto: update`, so the application updates the mapped schema during startup. A dedicated database migration strategy has not been added.

### 3. Provision the first administrator (optional)

The initial administrator bootstrap is disabled by default. To create the first administrator automatically when the application starts, add the following variables to the same local `.env` file:

```env
BOOTSTRAP_ADMIN_ENABLED=true
BOOTSTRAP_ADMIN_USERNAME=admin
BOOTSTRAP_ADMIN_EMAIL=admin@example.com
BOOTSTRAP_ADMIN_PASSWORD=replace_with_a_strong_password
```

The bootstrap runs through Spring Boot's `ApplicationRunner`. It creates an administrator only when bootstrap is enabled and no administrator already exists. The supplied credentials are validated and the password is BCrypt-encoded before persistence.

After the first administrator has been created, set `BOOTSTRAP_ADMIN_ENABLED=false` or remove that variable. Keep the credentials private and never commit the `.env` file. The bootstrap is intended for a single application instance during initial setup; simultaneous first-starts across multiple instances have not been made concurrency-safe.

### 4. Start the application

From the project root:

```bash
mvn spring-boot:run
```

The API will be available at the host and port configured by the Spring Boot application.

### 5. Run tests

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
- Payment processing and payment-provider integration are not implemented. The booking status transition is structured so a future payment integration can supply a successful or failed result.
- The current booking model stores selected seat identifiers and checks conflicts against active bookings; it is not a separate physical seat-inventory or seat-map management system.
- Movie search is database-backed and paginated, while several other collection endpoints currently return lists without pagination.
- Application-level username and email normalization/checks do not replace database unique constraints. Concurrent registration requests can still race until database-level uniqueness is enforced.
- Theatre capacity validation and initial administrator bootstrap have not been verified under concurrent multi-instance execution.
- Automated integration and concurrency coverage against PostgreSQL remains an important verification task.

## Engineering focus

Seatly is designed as a practical backend engineering project, with emphasis on REST API design, layered architecture, persistence, authentication, authorization, transactional workflows, validation, and data integrity. The booking lifecycle provides a concrete domain for reasoning about concurrent requests and state transitions.
