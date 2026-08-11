# OmniCare Backend

Spring Boot 3.5 backend for the existing `OmniCare-FE` React application. The default profile uses a file-backed H2 database and seeds a complete demo dataset on first startup.

## Requirements and Run

- Java 21
- Maven 3.9+

```powershell
mvn spring-boot:run
```

The API listens on `http://localhost:3001/api`. Start the frontend from `../OmniCare-FE` with `npm run dev`; it uses this URL by default.

Default administrator:

```text
email: admin@omnicare.ai
password: Admin123!
```

Set `OMNICARE_JWT_SECRET` to a random secret of at least 32 bytes before deployment. For PostgreSQL, activate the `postgres` profile and configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

## Remote MySQL

The `mysql` profile connects only through the `DB_URL` you provide; it never falls back to a local MySQL instance. Create an empty database on your MySQL server, allow the machine running the backend to connect, then configure the connection values in the deployment environment (not in Git):

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:DB_URL = "jdbc:mysql://YOUR_MYSQL_HOST:3306/omnicare?useSSL=true&serverTimezone=UTC"
$env:DB_USERNAME = "YOUR_MYSQL_USER"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$env:OMNICARE_JWT_SECRET = "a-random-secret-with-at-least-32-bytes"
mvn spring-boot:run
```

Hibernate will create and update the OmniCare tables on that remote database. For production, restrict the MySQL user's permissions to the `omnicare` database and use the TLS settings required by your MySQL provider.

## Authentication

`POST /api/auth/login` is public. Every other API requires `Authorization: Bearer <token>`. Administrative mutations use method-level role checks. Tokens are stateless and expire after eight hours by default.

## Frontend API Contract

| Area | Method and path | Request | Response |
| --- | --- | --- | --- |
| Auth | `POST /auth/login` | `{ email, password }` | JWT, expiry, user |
| Auth | `GET /auth/me`, `POST /auth/logout` | none | user / `204` |
| Dashboard | `GET /dashboard/stats` | none | totals and trends |
| Analytics | `GET /analytics/activity`, `/analytics/health` | none | chart series |
| Residents | `GET /residents`, `/residents/{id}` | search/status query | resident DTOs |
| Families | `GET /families`, `/families/{id}` | search/page/pageSize | paginated summary/detail |
| Elders | `GET /elders`, `/elders/{id}` | search/status/risk/page | paginated detail |
| Devices | `GET /devices`, `/devices/{id}` | search/status/page | paginated detail |
| Devices | `POST /devices/connectivity-check` | none | refreshed device page |
| AI events | `GET /ai-events`, `/ai-events/{id}`, `/ai-events/stats` | filters/page | paginated events/stats |
| AI events | `POST /ai-events/{id}/review` | none | reviewed event |
| Alerts | `GET /alerts`, `/alerts/{id}`, `/alerts/stats` | filters/sort/page | paginated alerts/stats |
| Alerts | `POST /alerts/{id}/acknowledge`, `/resolve` | none | updated alert |
| Alerts | `GET /alerts/export` | none | CSV download |
| Reports | `GET /reports`, `POST /reports` | filters / `{ type, elderId?, from?, to? }` | paginated/created report |
| Reports | `GET /reports/{id}/download` | none | report download |
| Profile | `GET/PUT /users/me` | `{ name, email, phone }` | user |
| Profile | `PUT /users/me/password` | current/new/confirm password | `204` |
| Preferences | `GET/PUT /users/me/preferences` | boolean preferences | preferences |
| Settings | `GET/PUT /settings/detection` | thresholds and system flags | settings |
| Notifications | `GET /notifications`, `POST /notifications/read-all` | page / none | notification page / `204` |
| Monitoring | `GET /monitoring/feed` | none | camera monitoring feeds |

Administrative CRUD is also provided for `/families`, `/elders`, and `/devices` through `POST`, `PUT`, and `DELETE`.

## Persistence and Validation

JPA manages `users`, `user_preferences`, `families`, `elders`, `devices`, `ai_events`, `alerts`, `alert_actions`, `reports`, `system_settings`, and `notifications`. H2 stores data under `./data`; PostgreSQL uses the same entity schema.

Bean Validation covers login, profile, family, elder, device, report, and password request DTOs. Detection settings enforce sensitivity `0..100`, heart-rate threshold `30..250`, and inactivity `1..72` hours. Errors use a consistent JSON envelope with status, code, message, field errors, and trace ID.

Run `mvn test` for the integration suite covering authentication, authorization, resident lookup, alert workflow, report generation/download, and persisted settings.
