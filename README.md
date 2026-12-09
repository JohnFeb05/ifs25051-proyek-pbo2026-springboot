# SciCard

Web flashcards for science concepts, built with Java 25, Spring Boot, Vaadin, JDBC, and PostgreSQL.

## Run locally

1. Install Java 25 and Maven.
2. Create the PostgreSQL database named in `DB_DATABASE` (`pbo2026_cashflow` in the example).
3. Copy `.env.example` to `.env`, then set the database credentials and `ROOT_PASSWORD`. The seeded administrator signs in with `ROOT_USERNAME`.
4. Run `mvn spring-boot:run`.
5. Open `http://localhost:8080`.

The application creates its schema at startup. Uploaded profile images and diagrams are stored in the configured `UPLOAD_DIR`. AI flashcard generation is enabled when `OPENAI_KEY`, `OPENAI_ENDPOINT`, and `OPENAI_MODEL` are configured.
Passwords are stored using BCrypt. Existing SHA-256 password hashes are upgraded automatically after a successful login.
Users sign in with a username. Existing accounts receive a username from the part of their email before `@`; a numeric suffix is added if that username is already taken.
New account registration asks only for a username and password. The display name initially matches the username and can be changed later in the profile.

## Tests

Run `mvn test`. Unit tests use in-memory repositories; JDBC repository tests use H2 in PostgreSQL compatibility mode.
