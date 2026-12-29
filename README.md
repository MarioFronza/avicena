# Avicena

Clinic management for the desktop: patients, doctors, nurses, receptionists, a daily agenda, diagnoses and prescriptions, with role-based access.

## Requirements

- Docker (with Compose)
- No local JDK required: the Gradle wrapper provisions Java 25

## Running locally

```bash
cp .env.example .env   # then set a real password
docker compose up -d
./gradlew :app:desktopApp:run
```

The first run creates the schema and asks for the administrator account.

## Configuration

No credentials are committed. Each setting is read from a Java system property, then an environment variable, then the `.env` file in the working directory. A missing one stops the app with an error.

- `AVICENA_DB_URL`
- `AVICENA_DB_USER`
- `AVICENA_DB_PASSWORD`

## Development

```bash
./gradlew build            # Spotless check and every test, needs Docker
./gradlew test -Punit      # unit tests only
./gradlew spotlessApply    # format
```

See [docs/architecture.md](docs/architecture.md) for how it is built.
