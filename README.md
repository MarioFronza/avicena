# Avicena

Clinic management for the desktop: patients, doctors, nurses, receptionists, a daily agenda, diagnoses and prescriptions.

Avicena started in 2021 as a college project for Programming II at UDESC. Years later it became a playground for testing AI coding agents: the whole refactor, from the legacy NetBeans app to the current architecture, was done by agents under review.

## Evolution

| v1.0.0 (college project) | v2.0.0 (refactored with agents) |
|---|---|
| ![v1 home](docs/screenshots/v1-home.png) | ![v2 sign in](docs/screenshots/v2-sign-in.png) |
| ![v1 patient](docs/screenshots/v1-patient.png) | ![v2 patients](docs/screenshots/v2-patients.png) |
| ![v1 appointment](docs/screenshots/v1-appointment.png) | ![v2 agenda](docs/screenshots/v2-agenda.png) |

Each step is a [release](https://github.com/MarioFronza/avicena/releases). [docs/architecture.md](docs/architecture.md) describes the current design.

## Running

Requires Docker. The Gradle wrapper downloads Java 25.

```bash
cp .env.example .env   # then set a real password
docker compose up -d
./gradlew :app:desktopApp:run
```

The first run asks for the administrator account.

Run every test with `./gradlew build`.
