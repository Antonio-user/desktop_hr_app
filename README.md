# MiaraTech ERP (Desktop)

JavaFX + PostgreSQL desktop application for internal ERP: HR, Finance, Projects, Productivity.

## Tech Stack
- Java 17, JavaFX 21
- Maven
- Hibernate ORM 6 (Jakarta), HikariCP
- PostgreSQL, Flyway migrations
- ControlsFX, Ikonli
- Logback, JUnit 5

## Run
1. Ensure Java 17 and Maven are installed.
2. Configure database via `src/main/resources/application.properties` or environment variables.
3. Create database and run migrations automatically on startup.
4. Start the app:

```bash
mvn clean javafx:run
```

## Packaging (later)
- Use `javafx-maven-plugin` jlink profile or `jpackage` for installers.

## Structure
- `src/main/java/com/miaratech/erp/` core app
- `src/main/resources/ui/` FXML and CSS
- Modules (to be expanded): `hr`, `projects`, `finance`, `productivity`
