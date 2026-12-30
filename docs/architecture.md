# Architecture

How Avicena is built: the stack, the server layers, the desktop app, the tests and the database.

## Technologies

- Java 25, Gradle with a version catalog
- PostgreSQL with jOOQ, Flyway and HikariCP
- Swing with FlatLaf for the desktop app
- iText for the prescription PDF, PBKDF2 for passwords
- JUnit 5, Testcontainers and ArchUnit for tests
- Docker Compose for the local database

## Modules

The layout follows [siga-bot](https://github.com/MarioFronza/siga-bot), which follows the clean architecture of [FC3 admin catalogo](https://github.com/devfullcycle/FC3-admin-catalogo-de-videos-java). Each module only sees the modules its arrow points to:

```
server/domain  <-  server/application  <-  server/infrastructure  ->  shared/api  <-  app/shared  <-  app/desktopApp
```

### `server/domain`

One package per aggregate: `patient`, `doctor`, `nurse`, `receptionist`, `appointment`, `diagnosis` and `user`. Each aggregate is an immutable record implementing `AggregateRoot` with a typed `Identifier` (a UUID the domain creates). It validates itself and its value objects through the fluent `Validator`, so there is no base class and no separate validator per aggregate. The four people aggregates are `PersonRole`s that share `person` (`Person`, `Cpf`, `Address`, `MaritalStatus`) and one generic `PeopleGateway<T, ID>`. The other aggregates keep their own `XxxGateway`.

`AppointmentStatus` is the appointment lifecycle. A `SCHEDULED` appointment can be diagnosed or deleted. A `DIAGNOSED` one can only be prescribed. `require(action)` refuses anything else with the reason, and the use cases ask it instead of checking flags.

Validation collects every `Error` in a `Notification`, and `ThrowsValidationHandler` fails on the first one. Failures are `DomainException`s: `NotificationException` for invalid data and `NotFoundException` for a missing aggregate. The module depends on nothing but Java. `testFixtures` holds `Fixtures`, the valid aggregates every test module builds on.

### `server/application`

One folder per use case, such as `person/create` or `diagnosis/prescription`. Each folder has its `Command` and `Output` when it needs them, an `XxxUseCase` interface extending the functional `UseCase`, `UnitUseCase` or `NullaryUseCase`, and a final `DefaultXxxUseCase`. The people use cases are generic over the role, so patients, doctors, nurses and receptionists share them. The module depends only on the domain.

Rules that span aggregates live here: a cpf is unique across every person, a person with appointments cannot be deleted, an appointment with a diagnosis cannot be deleted, an appointment needs a doctor or a nurse, and only the doctor role can print a prescription. The first administrator is created by `user/setup/create`, which refuses once any user exists.

### `server/infrastructure`

- `<aggregate>/XxxPostgresGateway`: the gateways over jOOQ. `PeoplePostgresGateway` stores the person, the address and the marital status, and a `RoleTable` of functions describes each role's own table, so `PatientPostgresGateway.using(dsl)` is a factory, not a subclass. `persistence/Columns` builds the column map that insert and update share. `persistence/Constraints` turns a unique violation into the same field error the use case would raise.
- `api/controllers`: implement the `shared/api` interfaces. One generic `PeopleController` serves the four roles with a `RolePresenter` of functions. Each method calls one use case through `GlobalExceptionHandler`, which turns a domain failure into an `ApiException`. `FormInput` parses form strings into numbers and ids, and `<aggregate>/presenters` map between `shared/api` records and the domain.
- `services`: `Pbkdf2PasswordHasher` and `ITextPrescriptionPrinter`.
- `configuration`: wires everything by hand, with no DI framework. `usecases/XxxUseCaseConfig` (`PeopleUseCaseConfig.of(type, gateway, hasAppointments)` for the roles), `AppConfig.api(...)` returning `AvicenaApi`, `Server.start(Settings)` and `properties/Settings`.
- `testFixtures`: `TestDatabase`, `@IntegrationTest` and `E2E.api()`, shared with the app tests.

### `shared/api`

The contract every front end uses. `AvicenaApi` groups one `XxxAPI` per aggregate, and one `PeopleAPI<Request, Response>` per role. Requests carry what a form sends (strings for numbers, ids as strings) and responses carry plain values. A failure is an `ApiException` with a `Kind` (`INVALID`, `NOT_FOUND`, `REJECTED`, `UNEXPECTED`) and its field errors. It depends on nothing but Java, so a web or Compose front end can reuse it unchanged.

## Apps

`app/shared` holds the view logic that does not depend on a UI toolkit: `Permissions` (which sections and actions each role gets), `PagedSearch`, `Agenda`, `Authentication` and `FieldErrors`. A future front end reuses it next to `shared/api`.

`app/desktopApp` is the Swing app. `Main` is the only class that touches the server: it loads `Settings`, starts the server in process and hands `AvicenaApi` to `MainWindow`. Every screen gets the API and a `Dialogs` through its constructor. Nothing extends a Swing class: a screen implements `Screen` and composes a `ScreenFrame`, `Form`, `RecordTable` and `DateTimeInput` wrap their component, renderers are lambdas, and a role form is one `PersonForm` built from a `Fields` function. `ArchitectureTest` pins this. No API call runs on the event dispatch thread: `Dialogs.load`, `run` and `attempt` hand the work to `Tasks`, which runs it on a background executor and returns the result to the EDT. Swing fields are read on the EDT before the work starts, and `PagedSearch` and `Agenda` are immutable values, so no state is shared across threads. Tests use inline executors and stay synchronous.

- First run asks for the administrator. Later runs ask to sign in.
- `Workspace` is a sidebar with the sections the role may open: Agenda, Patients, Doctors, Nurses, Receptionists and Users.
- Agenda lists one day at a time. From an appointment, a doctor or nurse records the diagnosis, and a doctor saves and opens the prescription PDF.
- Patients, Doctors, Nurses and Receptionists are searchable, paged lists with a form dialog per record. Patients also opens the history of a patient.
- Form errors show under their fields. Other failures show in a dialog.

| Role | Opens | Edits |
|---|---|---|
| Admin | every section | every section, diagnoses |
| Receptionist | Agenda, Patients | Agenda, Patients |
| Doctor | Agenda, Patients | diagnoses, prescriptions |
| Nurse | Agenda, Patients | diagnoses |

## Tests

`./gradlew test` runs every test. Tests that need Docker are tagged `integration` (`@IntegrationTest`): they share one Testcontainers Postgres per module, truncated before each test class instance. For a fast unit run, leave them out:

```bash
./gradlew test -Punit
```

- `server/domain` and `server/application`: unit tests, the use cases against in-memory gateways.
- `server/infrastructure`: gateway and schema tests, end-to-end tests under `e2e/` that drive `AvicenaApi`, and `ArchitectureTest`.
- `app/shared`: unit tests of the view logic.
- `app/desktopApp`: the screens, headless, against the real `AvicenaApi`, plus an `ArchitectureTest` that keeps the screens away from the server.

## Database

Flyway migrates the schema on startup from `server/infrastructure/src/main/resources/db/migration`, and the build generates the jOOQ classes from those same migrations on a throwaway Postgres 16 container. A query that no longer matches the schema fails to compile, so building `server/infrastructure` needs Docker.

- Add a new `V<n>__<description>.sql` for every schema change. Never edit a migration that already ran, because Flyway checks their checksums. `V1` to `V12` still name the Portuguese tables they renamed.
- Constraint names follow `<table>_<column>_{fkey,key,idx,check}`. Every foreign key is indexed, required ones are `NOT NULL`, and numbers that cannot be negative have a check. `SchemaTest` pins this.
- Every aggregate table has a bigint `id` for joins and a UUID `external_id` that the domain owns.
- A migration that seeds a lookup table must add it to the seeded tables in `TestDatabase`, or the tests wipe the seed rows.
