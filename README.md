# Marketplace — classifieds web application

A Kufar-like classifieds site: users register, post listings with photos,
search and filter listings, and view seller profiles.

Study project for the Innowise Java course (Assignment 8, Middle level).

## Features

- Registration with profile details (name, phone, city) and login with username and password
- Posting listings with title, description, price, city and up to 9 photos
- Search across all listings by keywords (title and description), filter by city,
  sort by date or price, pagination
- Listing page with photos and a link to the seller
- Seller page with profile details and all seller's listings;
  the phone number is visible to logged-in users only
- Custom error pages

## Tech stack

Java 21 · Spring Boot 4.2 · Spring MVC · Thymeleaf · Spring Security 7
(form login, BCrypt, CSRF) · Spring Data JPA / Hibernate 7 · PostgreSQL 18 ·
Bean Validation · JUnit 5 · Mockito · MockMvc · JaCoCo · Docker · Docker Compose

## Run with Docker

Requirements: Docker Desktop.

```bash
docker compose up --build
```

Open http://localhost:8080.

- Stop: `Ctrl+C`
- Remove containers (data is kept in volumes): `docker compose down`
- Remove containers and all data: `docker compose down -v`

## Run locally

Requirements: JDK 21+, PostgreSQL.

1. Create the database:
   ```sql
   CREATE DATABASE marketplace;
   ```
2. Create `config/application.properties` in the project root (it is git-ignored):
   ```properties
   spring.datasource.password=your_password
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
   ```

### Configuration

| Environment variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/marketplace` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | empty |

Uploaded photos are stored in the `uploads/` folder.

## Tests and coverage

```bash
./mvnw verify
```

The coverage report is generated at `target/site/jacoco/index.html`.
`MarketplaceApplicationTests` starts the whole application and needs a running PostgreSQL.

## Project structure

```
src/main/java/com/innowise/marketplace
├── config       security and web configuration
├── controller   Spring MVC controllers
├── dto          form objects and sort options
├── exception    application exceptions
├── model        JPA entities
├── repository   Spring Data JPA repositories
└── service      business logic and photo storage
```

## Possible improvements

- Full-text search (PostgreSQL `tsvector`) instead of `LIKE`
- Database migrations (Flyway) instead of `ddl-auto=update`
- Repository tests with Testcontainers
- Editing and deleting listings, photo thumbnails
- REST API