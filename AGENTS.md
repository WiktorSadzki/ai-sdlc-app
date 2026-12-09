## Sposób pracy

- Repozytorium: GitHub, `WiktorSadzki/ai-sdlc-app`. Issues i pull requesty obsługuj przez `gh`.
- Każda zmiana zaczyna się od issue. Gałąź: `ticket/<nr>-<krótki-opis>`, np. `ticket/3-kara-za-spoznienie`.
- Implementacja metodą TDD: najpierw test, który nie przechodzi.
- Kod, nazwy i komentarze po angielsku. Komunikaty dla użytkownika po polsku.
- Commity po polsku, w trybie rozkazującym, z numerem issue: `Dodaj karę za spóźniony zwrot (#3)`.
- Nie zmieniaj istniejących testów, żeby przeszły. Nie commituj na `main`, nie scalaj pull requestów.

# Repository Guidelines

## Project Structure & Module Organization

Java 17 Maven console app for a sports equipment rental (listing, rentals, returns, fee calculation). Source lives in `src/main/java` under `pl.put.io.rental`, tests mirror the layout in `src/test/java`, seed data in `src/main/resources` (`customers.csv`, `equipment.csv`).

- `domain` — `Equipment`, `Customer`, `Rental`, `FeeCalculator`, `RentalException`; no dependencies on other packages
- `app` — `RentalService` use cases and repository interfaces
- `infra` — in-memory repository implementations and `CsvLoader`
- `cli` — `Main` entry point and `Console`

Dependency direction is one-way: `cli → app → domain`; `infra` implements the `app` interfaces.

## Build, Test, and Development Commands

Requires JDK 17+; use the bundled Maven wrapper (no system Maven needed).

- `.\mvnw.cmd -q test` (Windows) / `./mvnw test` (Linux/macOS) — compile and run all tests
- `mvnw.cmd -q package -DskipTests` — build the executable JAR
- `java -jar target/sport-rental-1.0-SNAPSHOT.jar` — run the console app; commands can also be piped via stdin (e.g. `echo list | java -jar ...`). `help` lists commands; `next <dni>` advances the simulated current date.

## Coding Style & Naming Conventions

- 4-space indentation; no formatter or linter is configured, so match the surrounding style
- `PascalCase` types, `camelCase` members, lowercase packages (`pl.put.io.rental.*`)
- Keep `domain` plain Java — no frameworks, no CLI or repository imports
- All amounts are `long` in grosze; never `double` or `BigDecimal`-style currency types
- The current date is injected into `RentalService` (e.g. `today::get`); do not call `LocalDate.now()` in service or domain code

## Testing Guidelines

- JUnit 5 (`junit-jupiter`) run by Maven Surefire; all tests must pass before a change is complete
- Run one class: `mvnw.cmd test -Dtest=RentalServiceTest`
- Test classes mirror main packages: `RentalServiceTest`, `FeeCalculatorTest`, `CsvLoaderTest`, …
- Name methods after the behavior under test: `earlyReturnChargesOnlyDaysUsed`, `returnOnTheSameDayCountsAsOneDay`
- Tests must not depend on the wall clock or the filesystem — pass explicit dates and in-memory repositories

## Commit & Pull Request Guidelines

- Commit messages in Polish, short and descriptive (existing history: `Projekt startowy`)
- PRs: describe the change and the commands you ran; include tests for any fee-calculation or domain-rule change

## Domain Rules to Preserve

- Fee = daily rate × days from rental start to return, computed on return by `FeeCalculator`
- A same-day return counts as 1 day; an early return bills only the days actually used
- A return date earlier than the rental date is rejected with `RentalException`; double returns are rejected
