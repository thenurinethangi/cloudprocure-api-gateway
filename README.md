# CloudProcure API Gateway

## Submission identity

- Student Name: `<STUDENT_NAME>`
- Student Number: `<STUDENT_NUMBER>`
- Slack Handle: `<SLACK_HANDLE>`
- GCP Project ID: `<GCP_PROJECT_ID>`

## Role and stack

Java 25, Spring Boot 4.1.0, Spring Cloud Gateway 2025.1.2, Config Client, Eureka Client, LoadBalancer, and Actuator. This is the only browser-facing backend entry point. It routes the approved `/api/**` paths through Eureka, adds/propagates `X-Request-ID`, applies configurable CORS, and converts unavailable downstreams to `ProblemDetail`. It never routes `/internal/**`.

## Build, test, and run

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
$env:SPRING_PROFILES_ACTIVE='local'
$env:CONFIG_SERVER_URL='http://localhost:8888'
.\mvnw.cmd spring-boot:run
```

Start Config, Eureka, and business services first. Health: `http://localhost:8088/actuator/health`. Public route groups are `/api/procurement`, `/api/suppliers`, `/api/catalog-items`, and `/api/orders`. `CORS_ALLOWED_ORIGINS` defaults locally to `http://localhost:3000` and must be explicit in production.

The baseline has no authentication. Future production hardening authenticates OAuth2/OIDC/JWT here and authorizes again in relevant services.
