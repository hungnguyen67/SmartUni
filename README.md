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

## Quick start

```bash
# Requires: JDK 17 · Node 18.x · MySQL 8
mysql -u root -p -e "CREATE DATABASE smartuni CHARACTER SET utf8mb4"
# create backend/src/main/resources/application.properties (template below)

cd apps/api && mvn spring-boot:run        # API  http://localhost:8001
cd apps/web && npm install && npm start   # UI   http://localhost:4200
```

```properties
server.port=8001
spring.datasource.url=jdbc:mysql://localhost:3306/smartuni
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
jwt.secret=a-secret-at-least-32-characters-long
jwt.expiration=86400000
```

> `application.properties` and `data.sql` are gitignored, so a fresh clone ships with neither config nor seed data — see [First account](#first-account).
>
> Put the properties file at `apps/api/src/main/resources/application.properties`, next to the code it configures.

Or run both in containers — nginx proxies `/api` and `/ws` to the API:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.demo.yml up -d --build
```

That demo stack adds MySQL, exposes the UI at `:4200` and seeds three accounts (`infra/seed/demo-data.sql`), password `Demo@123`:

| Email | Role | Lands on |
| :--- | :--- | :--- |
| `admin@smartuni.edu.vn` | ADMIN | `/dashboard` |
| `lecturer@smartuni.edu.vn` | LECTURER | `/home/schedule` |
| `student@smartuni.edu.vn` | STUDENT | `/home/schedule` |

## Three roles

| Role | Screen | Can do |
| :--- | :--- | :--- |
| `ADMIN` | `/dashboard` | Users, faculties, programs, training programs, subjects, semesters, administrative classes, lecturers, students, course sections, schedules, exams |
| `LECTURER` | `/home` | Take attendance per session, enter coursework/midterm/final scores, lock grade sheets, view assigned classes and exam slots |
| `STUDENT` | `/home` | Register or drop courses, timetable, curriculum, transcript, exam schedule |

## Highlights

- **Grades can't be locked while a component is missing** — enforced in the backend, not just by hiding the button.
- **Live enrollment counts** — when a student registers or drops a course, the lecturer's roster updates over WebSocket `/topic/enrollment-updates`.
- **No `alert()` anywhere** — every message goes through the `FlashMessage` toast system.

## Stack

**Backend** Java 17 · Spring Boot 2.7.14 · Spring Security (JWT, Google OAuth2) · Spring Data JPA · MySQL 8
**Frontend** Angular 15.2 · Tailwind CSS 3.3 · RxJS · STOMP + SockJS
**Packaging** Docker multi-stage: Maven → JRE alpine, Node → nginx
**Layout** monorepo — `apps/api`, `apps/web`, `infra/` → [project structure](docs/project-structure.md)

## Troubleshooting

- `Could not resolve placeholder 'jwt.secret'` → no `application.properties`, or `jwt.secret` shorter than 32 characters.
- API calls go to `:8001` but the app starts on `:8080` → `server.port=8001` is missing.
- `blocked by CORS policy` → open the UI at `http://localhost:4200`; it is the only origin `SecurityConfig` allows.

## Known limitations

- **Docker needs work before it is a product:** `infra/nginx` now proxies `/api` and `/ws`, but the compose file still has no MySQL service and no domain/TLS, and the `prod` profile expects config that is not in the image.
- Several frontend services still hardcode `http://localhost:8001`, and the OAuth2 redirects hardcode `localhost:4200` → behind the nginx proxy those should become `/api` and a real host.
- No automated tests or CI; four admin routes (`knowledge-blocks`, `grades`, `reports`, `notifications`) are placeholders.

## First account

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
