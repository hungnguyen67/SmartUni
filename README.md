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

A university management system for the Vietnamese academic model — catalogue, course registration,
timetabling, attendance, exam scheduling and grade sheets — with an admin, a lecturer and a student
side, in one Spring Boot API and one Angular app.

| Role | Landing | Scope |
| :--- | :--- | :--- |
| ADMIN | `/dashboard` | Faculties, majors, curriculums, subjects, semesters, administrative classes, lecturers, students, course sections, schedules, exams, users |
| LECTURER | `/home` | Assigned sections, attendance per session, coursework / midterm / final scores, grade sheet lock, exam slots |
| STUDENT | `/home` | Course registration and drop, weekly timetable, curriculum, transcript, exam schedule |

## Quick start

```bash
# needs JDK 17 · Maven 3.8+ · Node 18.x · MySQL 8
mysql -u root -p -e "CREATE DATABASE smartuni CHARACTER SET utf8mb4"
# create apps/api/src/main/resources/application.properties first — see Setup

cd apps/api && mvn spring-boot:run        # API  http://localhost:8001
cd apps/web && npm install && npm start   # UI   http://localhost:4200
```

The properties file must carry a 32+ character `jwt.secret` **and** placeholder Google OAuth2
credentials, because `SecurityConfig` calls `oauth2Login()` unconditionally and the app will not
boot without them. The exact template, the Docker demo stack and the three demo accounts are in
[Setup](docs/setup.md).

## Docs

| Page | What it answers |
| :--- | :--- |
| [Setup](docs/setup.md) | Install, config, local run, Docker demo, first login |
| [HTTP API](docs/api.md) | Auth, all 16 controllers and their routes, `/topic` realtime, what is not enforced |
| [Architecture](docs/architecture.md) | Seven backend modules, request flow, persistence, Angular layout, infra |
| [Project structure](docs/project-structure.md) | The monorepo layout and the conventions behind it |

## Stack

**Backend** Java 17 · Spring Boot 2.7.14 · Spring Security (JWT, Google OAuth2) · Spring Data JPA · MySQL 8
**Frontend** Angular 15.2 · Tailwind CSS 3.3 · RxJS · STOMP + SockJS
**Packaging** Docker multi-stage: Maven → JRE alpine, Node → nginx

## Known limitations

- **Roles are a UI convention.** Only admin user management carries `@PreAuthorize("hasRole('ADMIN')")`; every other route is merely authenticated, and Angular guards keep the roles apart.
- **The grade lock trusts its caller.** `PUT /api/registrations/lock/{classId}` closes a class without checking scores — the three-component check lives in the Angular component.
- **No migration history, no tests, no CI.** The schema comes from `ddl-auto=update` plus a patch runner; four admin routes (`knowledge-blocks`, `grades`, `reports`, `notifications`) render the dashboard placeholder.
- **Docker is demo-grade.** The base compose file is api + web with no database; only the `-demo` overlay boots from a clean machine, and it publishes a demo root password and JWT secret over plain HTTP.
- **Absolute hosts.** About 30 frontend spots still point at `http://localhost:8001` and the OAuth2 redirects hardcode `localhost:4200`; behind nginx those should become `/api` and a real host.

---

<p align="center">
  <b>Nguyễn Tuấn Hưng</b> · hungnn91296@gmail.com · <a href="https://github.com/hungnguyen67">github.com/hungnguyen67</a><br>
  <sub>Bugs and feature requests → <a href="https://github.com/hungnguyen67/SmartUni/issues">Issues</a></sub>
</p>
