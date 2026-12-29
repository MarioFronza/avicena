# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Avicena is a clinic management desktop app (patients, doctors, nurses, receptionists, a
daily agenda, diagnoses and prescriptions, role-based access). It started as an academic
NetBeans project (UDESC, Programming II; original requirements in `REQUIREMENTS.md`) and
is now used for **refactoring practice**. Its layout mirrors
[siga-bot](https://github.com/MarioFronza/siga-bot), in Java instead of Kotlin.

`docs/architecture.md` is the full description. Read it before changing structure.

## Build & run

Gradle 9 (Kotlin DSL, version catalog in `gradle/libs.versions.toml`), Java 25 toolchain.
The Gradle daemon itself runs on Java 25 (`gradle/gradle-daemon-jvm.properties`) because
jOOQ codegen needs it.

```
cp .env.example .env          # then set a real password
docker compose up -d          # postgres:16-alpine
./gradlew :app:desktopApp:run
./gradlew build               # Spotless check + every test (needs Docker)
./gradlew test -Punit         # skip @IntegrationTest
./gradlew spotlessApply
```

`AVICENA_DB_URL`, `AVICENA_DB_USER` and `AVICENA_DB_PASSWORD` resolve from a system
property, then the environment, then `.env` (`configuration/properties/Settings`). There
are no defaults: a missing value throws `IllegalStateException`.

CI (`.github/workflows/ci.yml`) runs `./gradlew build` on Java 25 for every PR and every
push to `master`.

## Modules

```
server/domain  <-  server/application  <-  server/infrastructure  ->  shared/api  <-  app/shared  <-  app/desktopApp
```

Package root `br.udesc.ceavi.progii.avicena`, then `domain`, `application`,
`infrastructure`, `api`, `app` and `app.desktop`.

- **domain**: aggregates (`Patient`, `Doctor`, `Nurse`, `Receptionist`, `Appointment`,
  `Diagnosis`, `User`) with UUID identifiers, value objects, validators and `XxxGateway`
  interfaces. Pure Java. `testFixtures/Fixtures` builds valid aggregates.
- **application**: one folder per use case (`Command`, `Output.from`, abstract
  `XxxUseCase`, `DefaultXxxUseCase`). Cross-aggregate rules live here.
- **infrastructure**: `XxxPostgresGateway` (jOOQ), `api/controllers` implementing
  `shared/api`, `<aggregate>/presenters`, `GlobalExceptionHandler`, `FormInput`,
  `configuration` (hand wiring, `AppConfig.api(...)`, `Server.start`), `services` (PBKDF2,
  iText). `testFixtures` has `TestDatabase`, `@IntegrationTest` and `E2E.api()`.
- **shared/api**: the front-end contract. `AvicenaApi`, one `XxxAPI` per aggregate,
  string-based requests, `ApiException` with field errors. Pure Java.
- **app/shared**: toolkit-free view logic (`Permissions`, `PagedSearch`, `Agenda`,
  `Authentication`, `FieldErrors`).
- **app/desktopApp**: Swing + FlatLaf. Only `Main` touches `infrastructure`. Screens get
  `AvicenaApi` and `Dialogs` through constructors.

`ArchitectureTest` in `server/infrastructure` and in `app/desktopApp` pins these rules.

## Database

Flyway owns the schema (`server/infrastructure/src/main/resources/db/migration`). The build
generates jOOQ classes by running the migrations on a Testcontainers Postgres, so building
`server/infrastructure` needs Docker. Never edit an applied migration. A migration that seeds
a lookup table must add it to `TestDatabase`'s seeded set. `SchemaTest` pins constraint
naming, FK indexes, NOT NULLs and non-negative checks.

## Conventions

| Layer | Standard |
|---|---|
| Domain | `newXxx(...)` creates, `with(id, ...)` rebuilds, `update(...)` mutates; `validate(handler)` reports every invariant. `BigDecimal` for money and temperature, `LocalDateTime` for schedules, `String` for document numbers. |
| Gateway | `create`, `update` (missing row throws `NotFoundException`), `deleteById` (missing is a no-op), `findById: Optional`. People add `findByCpf`, `findAllById`, `findAll(SearchQuery)`. |
| Use case | One folder per verb. Failures are `NotificationException` or `NotFoundException`, never null. |
| Controller | Calls one use case per method through `GlobalExceptionHandler`. Parses strings with `FormInput`. Never returns domain objects. |
| Desktop | A screen extends `Screen`; a form implements `EditorForm`; dialogs go through `Dialogs` so tests use `RecordingDialogs`. |
| Tests | camelCase sentence names; plain JUnit assertions, expected first; real Postgres for anything below the API; no mocks; `@TempDir` for files. |

- **Everything is English**, except the applied migrations `V1`-`V12` that reference the
  old Portuguese table names.
- **No comments in code.**

## Known gaps

- Login has no lockout or password reset; an admin resets a password from Users.
- `appointments.department_id` exists in the schema (default `1`) but nothing uses it.
- The Agenda shows one day; there is no week view or search across days beyond patient
  history.
