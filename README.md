# bookingApp

A REST API for booking hotel rooms, built with Spring Boot and PostgreSQL.

## Features

- Room reservation management with reservation statuses
- Room availability check for a date range
- Detection of overlapping reservations
- Validation of path variables and request bodies
- Centralized exception handling with a consistent error response

## Tech stack

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA, Hibernate, JDBC
- PostgreSQL
- Maven

## Project structure

The code is grouped by feature:

```
com.albibey.bookingApp
├── reservations      # controller, service, repository, entity, mapper
│   └── availability  # room availability check
└── web               # global exception handler, error DTO
```

## How overlap detection works

Two date ranges overlap when each one starts before the other ends:

```
newStart < existingEnd AND existingStart < newEnd
```

The query applies this rule to reservations of the same room with a given status. A booking that starts on the day another one ends is not treated as a conflict.

## Getting started

**Requirements:** JDK 21 and a running PostgreSQL instance.

1. Clone the repository:
   ```bash
   git clone https://github.com/AlmazbekBazarbekov/bookingApp.git
   cd bookingApp
   ```
2. Set your database connection in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows use `mvnw.cmd spring-boot:run`.

## Roadmap

- Docker and Docker Compose setup
- Protection against concurrent double booking
- Automated tests
- API documentation
