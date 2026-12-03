# Appointment & Service Scheduling API

Layered RESTful API for managing service offerings, provider availability slots, and appointment lifecycles with JWT authentication and three-role authorization (`CLIENT`, `PROVIDER`, `ADMIN`), built with **Java 21** (or Java 17+), **Spring Boot**, **Spring Security (JWT)**, and **PostgreSQL / H2**[cite: 18, 19, 20, 21, 24].

## Roles & Lifecycle States

### Roles (`Role`)

* **`CLIENT`**: Registers publicly, browses services and availability slots, creates and cancels own appointments, and views own schedule.
* **`PROVIDER`**: Creates and edits own service offerings and availability blocks, views own schedule, and confirms, completes, or cancels own appointments.
* **`ADMIN`**: Lists and manages users (role updates and account activation/deactivation) and supports administrative catalog management[cite: 19].

### Appointment Statuses (`AppointmentStatus`)

* **`PENDING`**: Created by the client awaiting provider confirmation; reserves the time slot.
* **`CONFIRMED`**: Confirmed by the provider; keeps the time slot blocked against new bookings.
* **`CANCELLED`**: Cancelled by client or provider; releases the time slot.
* **`COMPLETED`**: Service completed by the provider after confirmation[cite: 19, 20].

## Domain Model

### Entities & Key Fields

* **`User` (`users`)**: `id` (`Long`, PK, `IDENTITY`), `name` (required), `email` (unique, required), `password` (BCrypt hash, required), `role` (`Role`, `EnumType.STRING`, required), `active` (`Boolean`, default `true`), `createdAt`, `updatedAt`[cite: 20].
* **`ServiceOffering` (`services`)**: `id` (`Long`, PK, `IDENTITY`), `name` (required), `description` (optional), `durationMinutes` (required, `> 0`), `price` (required, `>= 0`), `active` (`Boolean`, default `true`), `provider` (`User`, `@ManyToOne(fetch = FetchType.LAZY)`, required)[cite: 20].
* **`AvailabilitySlot` (`availability_slots`)**: `id` (`Long`, PK, `IDENTITY`), `provider` (`User`, `@ManyToOne(fetch = FetchType.LAZY)`, required), `dayOfWeek` (`DayOfWeek`, `EnumType.STRING`, `MONDAY` to `SUNDAY`), `startTime`, `endTime` (`LocalTime`), `active` (`Boolean`, default `true`)[cite: 21].
* **`Appointment` (`appointments`)**: `id` (`Long`, PK, `IDENTITY`), `client` (`User`, `@ManyToOne(fetch = FetchType.LAZY)`, required), `provider` (`User`, `@ManyToOne(fetch = FetchType.LAZY)`, required), `service` (`ServiceOffering`, `@ManyToOne(fetch = FetchType.LAZY)`, required), `startAt` (`LocalDateTime`, required), `endAt` (`LocalDateTime`, computed as `startAt.plusMinutes(service.durationMinutes)`), `status` (`AppointmentStatus`, `EnumType.STRING`, starts as `PENDING`), `notes` (`String`, optional)[cite: 21].

## Business Rules & Security

### Security & Error Handling

* **Stateless JWT Security (`SecurityConfig`, `JwtService`, `JwtAuthenticationFilter`)**:
   * Stateless session policy with CSRF disabled.
   * `/auth/**` public, `/admin/**` restricted to `ROLE_ADMIN`, and remaining routes require authentication.
   * `JwtAuthenticationFilter` validates `Authorization: Bearer <token>`, creates `UsernamePasswordAuthenticationToken` (`userId`, `null`, `authorities`), and populates `SecurityContextHolder` so `@AuthenticationPrincipal Long userId` is available in controllers.
* **Authentication & Account Checks (`AuthService`)**:
   * Registration validates unique email (`409` on duplicate), sets default `CLIENT` role (blocking `ADMIN` in public registration with `400`/`403`), encodes password via `PasswordEncoder`, and returns `AuthResponse` with JWT.
   * Login authenticates via `AuthenticationManager` / `PasswordEncoder` (`401` if invalid) and requires `user.active == true` (`403` if deactivated).
* **Uniform Error Responses (`GlobalExceptionHandler`)**:
   * Returns consistent JSON (`timestamp`, `status`, `error`, `message`, `path`) across `400`, `401`, `403`, `404`, and `409` responses[cite: 22, 24].

### Scheduling & State Transition Rules

* **Availability Slots (`AvailabilityService`)**: Requires `startTime.isBefore(endTime)` (`400`) and rejects overlapping active slots for the same `providerId` and `dayOfWeek` (`409`). Listing by provider verifies provider existence (`404`) and returns active slots[cite: 23].
* **Appointment Creation (`AppointmentService#create`)**: Runs in `@Transactional`, validates `client` and active `service` (`404`), derives `provider` from the service, calculates `endAt`, and enforces:
   1. Future start time (`startAt.isAfter(LocalDateTime.now())` -> `400`).
   2. `[startAt.toLocalTime(), endAt.toLocalTime())` fits within an active `AvailabilitySlot` for the provider on that `DayOfWeek` (`400`).
   3. No overlapping `PENDING` or `CONFIRMED` appointment for the same provider where `existing.startAt < endAt` and `existing.endAt > startAt` (`409`).
   4. Initial status `PENDING`.
* **Appointment Status Changes (`AppointmentService#changeStatus`)**: Runs in `@Transactional`, returns `404` if not found and `403` if `actorId` is neither `client` nor `provider`:
   * `CLIENT`: may only transition from `PENDING` or `CONFIRMED` to `CANCELLED`.
   * `PROVIDER`: may transition `PENDING` -> `CONFIRMED`, `PENDING` / `CONFIRMED` -> `CANCELLED`, or `CONFIRMED` -> `COMPLETED`.
   * Any other transition or modification on `CANCELLED` / `COMPLETED` returns `400`[cite: 23, 24].

## Endpoints & DTOs

### Authentication (`/auth`)

| Method | Endpoint | Access | Response / Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | Public | `AuthResponse` (`201 Created`) |
| `POST` | `/auth/login` | Public | `AuthResponse` (`200 OK`) |

### Admin Users (`/admin/users`)

| Method | Endpoint | Access | Response / Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/admin/users` | `ADMIN` | `Page<UserResponse>` (`role`, `page`, `size`) (`200 OK`) |
| `PATCH` | `/admin/users/{id}/role` | `ADMIN` | `UserResponse` (`200 OK`) |
| `PATCH` | `/admin/users/{id}/status` | `ADMIN` | `UserResponse` (`200 OK`) |

### Services (`/services`)

| Method | Endpoint | Access | Response / Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/services` | `PROVIDER`, `ADMIN` | `ServiceResponse` (`201 Created`) |
| `GET` | `/services` | Authenticated (or Public) | `Page<ServiceResponse>` (optional `providerId`) (`200 OK`) |
| `PUT` | `/services/{id}` | Owner `PROVIDER` / `ADMIN` | `ServiceResponse` (`200 OK`) |

### Availability (`/providers`)

| Method | Endpoint | Access | Response / Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/providers/me/availabilities` | `PROVIDER` | `AvailabilityResponse` (`201 Created`) |
| `GET` | `/providers/{providerId}/availabilities` | Authenticated (or Public) | `List<AvailabilityResponse>` (`200 OK`) |

### Appointments (`/appointments`)

| Method | Endpoint | Access | Response / Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/appointments` | `CLIENT` | `AppointmentResponse` (`201 Created`) |
| `GET` | `/appointments/me` | `CLIENT`, `PROVIDER` | `Page<AppointmentResponse>` (optional `status`, `Pageable`) (`200 OK`) |
| `PATCH` | `/appointments/{id}/status` | `CLIENT`, `PROVIDER` | `AppointmentResponse` (`200 OK`) |

### DTOs

* **Auth**: `RegisterRequest (name, email, password, role)`, `LoginRequest (email, password)`, `AuthResponse (token, userId, name, email, role)`
* **Admin Users**: `RoleUpdateRequest (role)`, `StatusUpdateRequest (active)`, `UserResponse (id, name, email, role, active)`
* **Services**: `ServiceRequest (name, description, durationMinutes, price)`, `ServiceResponse (id, name, description, durationMinutes, price, providerId, providerName, active)`
* **Availability**: `AvailabilityRequest (dayOfWeek, startTime, endTime)`, `AvailabilityResponse (id, providerId, dayOfWeek, startTime, endTime, active)`
* **Appointments**: `AppointmentRequest (serviceId, startAt, notes)`, `AppointmentStatusRequest (status)`, `AppointmentResponse (id, clientId, clientName, providerId, providerName, serviceId, serviceName, startAt, endAt, status, notes)`[cite: 24, 25]

## Getting Started

1. Generate a Maven project at `https://start.spring.io` using **Java 21** (or 17+), **Spring Boot** (e.g., `3.4.x` or `3.5.x`), **Jar** packaging, and dependencies: **Spring Web**, **Spring Data JPA**, **Spring Security**, **Validation**, and **PostgreSQL Driver** (or **H2 Database**), plus a JWT library such as `jjwt` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) or `java-jwt`[cite: 19].
2. Configure your database and JWT secret/expiration in `application.properties` or `application.yml` (avoiding hardcoded secrets in version control)[cite: 24, 25].
3. Run the application following the layered implementation order:
   1. Initializr setup & database configuration
   2. Enums and JPA entities (`model`)
   3. Repositories (`repositories`)
   4. JWT security (`JwtService`, `JwtAuthenticationFilter`, `SecurityConfig`) and `GlobalExceptionHandler`
   5. Services (`services`) with business rules
   6. DTOs (`dtos`) and controllers (`controllers`)[cite: 19, 20, 21, 22, 24, 25]

```bash
./mvnw spring-boot:run
```[cite: 19]
```[cite: 18, 19, 20, 21, 22, 23, 24, 25]