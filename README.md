# SciCard

Web flashcards for science concepts, built with Java 25, Spring Boot, Vaadin, JDBC, and PostgreSQL.

## Run locally

1. Install Java 25 and Maven.
2. Create the PostgreSQL database named in `DB_DATABASE` (`pbo2026_cashflow` in the example).
3. Copy `.env.example` to `.env`, then set the database credentials and `ROOT_PASSWORD`. The seeded administrator signs in with `ROOT_USERNAME`.
4. Run `mvn spring-boot:run`.
5. Open `http://localhost:8080`.

The application creates its schema at startup. Uploaded profile images and diagrams are stored in the configured `UPLOAD_DIR`. AI flashcard generation is enabled when `OPENAI_KEY`, `OPENAI_ENDPOINT`, and `OPENAI_MODEL` are configured.
Passwords are stored using BCrypt. Accounts with legacy SHA-256 password hashes are no longer supported and must be removed from the database.
On startup, the configured `ROOT_USERNAME` account's password is synchronized to `ROOT_PASSWORD`; other account details are preserved.
Users sign in with a username. Existing accounts receive a username from the part of their email before `@`; a numeric suffix is added if that username is already taken.
New account registration asks only for a username and password. The display name initially matches the username and can be changed later in the profile.

## Tests

Run `mvn test`. Unit tests use in-memory repositories; JDBC repository tests use H2 in PostgreSQL compatibility mode.

## Jenkins CI/CD

The pipeline in `Jenkinsfile` runs Maven tests and JaCoCo coverage, archives a Spring Boot JAR, scans vulnerabilities with Trivy, analyzes the code with SonarQube, waits for the Sonar quality gate, and requests deployment.

Configure these Jenkins job or folder environment variables before starting a build:

- `URL_REDEPLOY`: deployment API URL that receives the redeploy request.
- `URL_PROGRESS`: deployment API URL that returns deployment status.
- `DEPLOY_TOKEN`: access token for the deployment API.
- `WEBSITE_ID`: target website identifier.

Configure a Jenkins SonarQube server named `SonarQube` under **Manage Jenkins > System** and install these plugins:

- Docker Pipeline
- Pipeline Utility Steps (`readJSON`)
- JUnit
- Warnings Next Generation
- Maven Integration
- SonarQube Scanner

The Jenkins agent that runs Docker must allow Jenkins to access `/var/run/docker.sock`, use a Docker network named `cicd-network`, and run a container named `cicd-jenkins` for publishing artifacts. The pipeline also requires Docker because build, Sonar, Trivy, and deploy stages run in separate containers.
