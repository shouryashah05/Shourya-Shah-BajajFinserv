# Bajaj Finserv Hiring Task (Spring Boot)

This project automates the required flow:
1. On startup, calls `generateWebhook` API.
2. Chooses SQL answer based on last two digits of `regNo` (odd/even).
3. Submits `finalQuery` to the returned webhook URL with JWT in `Authorization` header.

No controller or manual endpoint trigger is used. The flow runs via `ApplicationRunner`.

## Tech Stack

- Java 17
- Spring Boot 3
- RestTemplate
- Maven

## Configure Your Inputs

Edit values in `src/main/resources/application.yml`:

- `app.candidate.name`
- `app.candidate.regNo`
- `app.candidate.email`
- `app.sql.question1`
- `app.sql.question2`

For your current regNo (`REG12347`), last two digits are `47` (odd), so `app.sql.question1` will be submitted.

## Run Locally

```bash
mvn clean spring-boot:run
```

## Build JAR

```bash
mvn clean package
```

Output JAR:

- `target/bajaj-finserv-test-0.0.1-SNAPSHOT.jar`

## Submission Checklist Mapping

Include in your form submission:

1. Public GitHub repository URL containing this code.
2. Committed JAR file in repository, for example:
   - `target/bajaj-finserv-test-0.0.1-SNAPSHOT.jar`
3. RAW downloadable GitHub JAR link format:
   - `https://raw.githubusercontent.com/<username>/<repo>/<branch>/target/bajaj-finserv-test-0.0.1-SNAPSHOT.jar`
4. Public JAR file link (same raw URL).

## Notes

- `Authorization` header is set to the returned `accessToken` exactly as required.
- `Content-Type` is `application/json` for both API calls.
