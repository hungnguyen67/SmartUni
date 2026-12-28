<div align="center">
  <img src="docs/banner.svg" alt="SmartUni — University Management System" width="100%">
</div>

<h3 align="center">Programs · Course Sections · Schedules · Exams · Grades</h3>

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-orange">
  <img alt="Spring Boot 2.7.14" src="https://img.shields.io/badge/Spring%20Boot-2.7.14-6DB33F">
  <img alt="Angular 15.2" src="https://img.shields.io/badge/Angular-15.2-DD0031">
  <img alt="MySQL 8" src="https://img.shields.io/badge/MySQL-8.0-4479A1">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-compose-2496ED">
</p>

Course registration, timetabling, attendance and grade sheets for a Vietnamese-style
university: one Spring Boot API, one Angular app, three roles, demo data included.

## Quick start

Needs **JDK 17 · Maven 3.8+ · Node 18.x · MySQL 8** (there is no `mvnw`, so Maven must be installed).

```bash
mysql -u root -p -e "CREATE DATABASE smartuni CHARACTER SET utf8mb4"
```

Create the config file — the `resources` directory is not in git, so create it first:

```bash
mkdir -p apps/api/src/main/resources
```

```properties
server.port=8001
spring.datasource.url=jdbc:mysql://localhost:3306/smartuni?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
jwt.secret=a-secret-at-least-32-characters-long
jwt.expiration=86400000
# SecurityConfig calls oauth2Login() unconditionally, so placeholder Google
# credentials are needed to boot even when only password login is used
spring.security.oauth2.client.registration.google.client-id=demo-client-id
spring.security.oauth2.client.registration.google.client-secret=demo-client-secret
```

Then, from the repo root, one process per terminal:

```bash
# terminal A — API on http://localhost:8001
cd apps/api && mvn spring-boot:run

# terminal B — UI on http://localhost:4200 (dev server proxies /api to :8001)
cd apps/web && npm install && npm start
```

> `application.properties` and `data.sql` are gitignored, so a fresh clone ships with neither
> config nor data — see [First account](#first-account).

### Docker demo

MySQL, API and UI in three containers; nginx proxies `/api` and `/ws` to the API.

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.demo.yml up -d --build
```

The UI is on `:4200`. The database starts empty: Hibernate creates the tables when the API
boots, and only then can the demo rows be imported (one time, from the repo root):

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.demo.yml \
  exec -T db mysql -uroot -psmartuni smartuni < infra/seed/demo-data.sql
```

Password for all three: `Demo@123`.

| Email | Role | Lands on |
| :--- | :--- | :--- |
| `admin@smartuni.edu.vn` | ADMIN | `/dashboard` |
| `lecturer@smartuni.edu.vn` | LECTURER | `/home/schedule` |
| `student@smartuni.edu.vn` | STUDENT | `/home/schedule` |

## Three roles

| Role | Screen | Can do |
| :--- | :--- | :--- |
| `ADMIN` | `/dashboard` | Users, faculties, majors (`programs`), curriculums (`training-programs`), subjects, semesters, administrative classes, lecturers, students, course sections, schedules, exams |
| `LECTURER` | `/home` | Take attendance per session, enter coursework/midterm/final scores, lock grade sheets, view assigned classes and exam slots |
| `STUDENT` | `/home` | Register or drop courses, timetable, curriculum, transcript, exam schedule |

## Highlights

- **Grades close only on complete data** — the sheet refuses to lock while any student is missing coursework, midterm or final.
- **Live enrollment counts** — when a student registers or drops a course, the lecturer's roster updates over WebSocket `/topic/enrollment-updates`.
- **No `alert()` anywhere** — every message goes through the `FlashMessage` toast system.

## Repository layout

```
apps/api    Spring Boot · modules: identity, people, academic, course,
            attendance, exam, common
apps/web    Angular · core (guards, services), features (admin, auth, student),
            shared (UI, flash messages)
infra       docker-compose (+ demo overlay), nginx, seed SQL
docs        banner, project structure → see docs/project-structure.md
```

## Stack

**Backend** Java 17 · Spring Boot 2.7.14 · Spring Security (JWT, Google OAuth2) · Spring Data JPA · MySQL 8
**Frontend** Angular 15.2 · Tailwind CSS 3.3 · RxJS · STOMP + SockJS
**Packaging** Docker multi-stage: Maven → JRE alpine, Node → nginx

## Troubleshooting

- `Could not resolve placeholder 'jwt.secret'` → no `application.properties`, or `jwt.secret` shorter than 32 characters.
- API calls go to `:8001` but the app starts on `:8080` → `server.port=8001` is missing.
- `blocked by CORS policy` → open the UI at `http://localhost:4200`; it is the only origin `SecurityConfig` allows.
- Startup fails with `ClientRegistrationRepository` → the placeholder Google client id/secret are missing from the properties file.

## Known limitations

- **Docker is demo-grade, not a deployment target.** The base `infra/docker-compose.yml` is api + web only and expects an external MySQL plus `prod` config that is not in the image; only the `-demo` overlay boots from a clean machine, and it publishes a demo root password and JWT secret with no domain or TLS.
- **No migration history.** The schema comes from `ddl-auto=update` plus a `DatabaseUpgradeService` patch runner — no Flyway or Liquibase, so there is no reproducible upgrade path.
- **The grade lock trusts its caller.** The three-component check lives in the Angular component, and the API endpoint does not re-validate.
- **One origin, many hardcoded hosts.** About 30 frontend spots still point at `http://localhost:8001`, and the OAuth2 redirects hardcode `localhost:4200`; behind nginx those should become `/api` and a real host.
- **No automated tests, no CI.** Four admin routes (`knowledge-blocks`, `grades`, `reports`, `notifications`) render the dashboard placeholder.

## First account

`infra/seed/demo-data.sql` is the ready-made path: three roles plus one account per role.
To start from hand-written data instead:

```sql
INSERT INTO roles (name, description) VALUES
  ('ADMIN','Administrator'), ('LECTURER','Lecturer'), ('STUDENT','Student');
```

Then insert a row in `users` with a BCrypt password (`new BCryptPasswordEncoder().encode("Admin@123")`) and the `ADMIN` `role_id`, and sign in at `/login`.

---

<p align="center">
  <b>Nguyễn Tuấn Hưng</b> · hungnn91296@gmail.com · <a href="https://github.com/hungnguyen67">github.com/hungnguyen67</a><br>
  <sub>Bugs and feature requests → <a href="https://github.com/hungnguyen67/SmartUni/issues">Issues</a></sub>
</p>
