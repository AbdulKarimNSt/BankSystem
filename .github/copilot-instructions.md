# Copilot instructions for BankSystem

## Project context

- This is a Java 25 (LTS) Maven project with Spring Boot, Spring MVC, Thymeleaf, JDBC,
  MySQL/MariaDB, and BCrypt.
- The web application is server-rendered with Thymeleaf. It is not a REST API.
- The project also has a Java console interface. Both interfaces use the same
  service and JDBC repository layers.
- Read `README.md` for current behavior, business rules, planned features, and
  local run instructions before changing related code.

## Architecture and implementation

- Keep responsibilities aligned with the existing layers:
  - `model`: domain entities, state, and domain-level validation.
  - `service`: business rules and operations shared by web and console.
  - `repository`: persistence contracts.
  - `repository/jdbc`: JDBC implementations.
  - `web`: Spring MVC controllers, session/role checks, and page navigation.
  - `view`: console menus and output.
- Do not introduce JPA, Spring Data repositories, entities/DTO conventions, or
  REST response wrappers unless the project is deliberately migrated to them.
- Follow existing constructor injection and naming/style in the surrounding
  classes. Keep user-facing messages and domain terminology in Indonesian.
- Controllers should handle web input, call services, and select views or
  redirects. Put business rules in services/models so the console path observes
  the same rules.
- Use `WebAkses` for existing web login and role checks. Enforce access on the
  server; hiding a menu item is not authorization.

## Database and money handling

- Use `BigDecimal` for monetary values; do not use `float` or `double`.
- Use the existing JDBC repository patterns and parameterized
  `PreparedStatement` queries. Do not concatenate user input into SQL.
- Keep balance changes and their transaction-history writes within the same
  `UnitOfWork` when following existing transaction flows. Preserve rollback and
  cache-reload behavior.
- `database/schema.sql` is the current MySQL/MariaDB schema, not a migration
  system. Update it when a requested code change requires a schema change, and
  document that existing databases may need a manual migration.
- Use `DbConfig` and `config/db.properties` for database configuration. Never
  commit credentials or replace configurable settings with hard-coded secrets.

## Authentication and sensitive behavior

- Use `PasswordUtil`/BCrypt for password handling. Never store or log plaintext
  passwords or expose password hashes to web templates.
- Preserve the protected behavior of the primary Admin account (`U001`) unless
  the user explicitly requests a change.
- Treat the bundled default credentials as demo-only. Do not present this
  application as suitable for real banking or production use.
- Do not imply that planned controls (such as audit logging, CSRF protection,
  login throttling, or configurable session timeout) already exist.

## Validation and tests

- Test the requested behavior, not just compilation. Preserve existing behavior
  outside the requested scope.
- Run the smallest relevant Maven command with the repository wrapper, for
  example `.\mvnw.cmd clean package`.
- The `Test*.java` classes are manual `main` programs, not JUnit tests. Run a
  specific one with
  `.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestTransaksi'`.
- Do not claim `.\mvnw.cmd test` executed those manual programs; it does not.
- Update `README.md` when a user-visible feature, setup step, route, business
  rule, schema, or test workflow changes.
