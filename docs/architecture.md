# Architecture

[← Back to the README](../README.md)

Two applications in one repository, plus the infrastructure that runs them.

## Backend — `apps/api`

Spring Boot 2.7 on Java 17, packaged as one jar. Packages are split by domain, not by layer:
each module owns its entities, repository, service and controller, and modules call each other
through services.

| Module | Owns | Classes |
| :--- | :--- | :--- |
| `identity` | accounts, roles, tokens, security | `User`, `Role`, `PasswordResetToken`, `JwtAuthenticationFilter`, `OAuth2AuthenticationSuccessHandler`, `SecurityConfig`, `CustomUserDetailsService`, `AuthController`, `ProfileController`, `UserManagementController` |
| `people` | the two profile halves | `LecturerProfile`, `StudentProfile`, `LecturerController`, `StudentController` |
| `academic` | the catalogue | `Faculty`, `Major`, `Subject`, `Curriculum`, `CurriculumSubject`, `KnowledgeBlock`, `AdministrativeClass`, `Semester`, plus subject prerequisites and equivalents |
| `course` | sections, registration, timetable | `CourseClass`, `CourseRegistration`, `ClassSchedulePattern`, `ClassScheduleInstance`, `CourseClassService`, `CourseRegistrationService`, `ScheduleService` |
| `attendance` | session attendance | `AttendanceSession`, `Attendance`, `AttendanceStatus` — no controller of its own, driven from `ScheduleController` |
| `exam` | exam schedule | `ExamSchedule`, `ExamSlot`, `ExamScheduleRoom`, `ExamSlotRoom`, `ExamStudentAssignment`, `ExamScheduleService` |
| `common` | cross-cutting | `WebSocketConfig`, `GlobalExceptionHandler`, `ApiException`, `DatabaseUpgradeService`, `EmailService` |

### A request

```
Angular service (core/services/*.service.ts)
  → /api/* → proxy.conf.json (dev) or nginx (containers)
  → JwtAuthenticationFilter (identity/security) — validates the bearer token
  → Controller → Service → Repository (Spring Data JPA) → MySQL
```

`JwtAuthenticationFilter` runs before `UsernamePasswordAuthenticationFilter` on every request
except the permitted ones, resolves the user through `CustomUserDetailsService`, and puts an
`Authentication` into the context — there is no session, the filter chain is stateless.

### Persistence

Hibernate owns the schema: `spring.jpa.hibernate.ddl-auto=update`. There is no Flyway or
Liquibase, and no migration files. `DatabaseUpgradeService` is a `CommandLineRunner` that fires
raw `ALTER TABLE` statements on boot — a patch for columns `update` failed to add on an existing
database. Some of those statements use `ADD COLUMN IF NOT EXISTS`, syntax that MySQL 8 rejects,
so they land in the catch block and only log a note. It keeps old local databases limping along,
but it means the schema has no reviewable history.

### Realtime

`WebSocketConfig` enables a simple broker on `/topic`, endpoint `/ws` with SockJS and
`setAllowedOriginPatterns("*")`. `CourseRegistrationService` publishes `REGISTERED` and `DROPPED`
to `/topic/enrollment-updates`; the Angular `websocket.service.ts` subscribes and pushes the new
counts into the lecturer's roster.

## Frontend — `apps/web`

Angular 15, standalone-free `AppModule` with eager routes, Tailwind for styling.

```
src/app
├── core
│   ├── auth        auth.guard.ts, auth.interceptor.ts, auth.service.ts
│   └── services    one service per backend area: course-class, registration,
│                   schedule, curriculum, subject, semester, faculty, major,
│                   lecturer, student, administrative-class, websocket
├── features
│   ├── admin       dashboard, users, faculties, programs (majors), curriculums,
│   │               subjects, semesters, administrative-classes, lecturers,
│   │               students, course-classes, schedule, exam-schedule
│   ├── auth        login-password, forgot-password, reset-password, change-password
│   └── student     curriculum, registration, grades, schedule, exam-schedule,
│                   administrative-class, course-class (lecturer screens:
│                   attendance and grade entry)
└── shared          dashboard-layout, user-layout, flash-message, mini-calendar,
                   password-input, password-checklist, generic components
```

`auth.interceptor.ts` attaches the bearer token; `auth.guard.ts` reads `data.role` from the route
and redirects to `/login` when the stored role does not match. Every message the user sees goes
through `FlashMessage` — there is no `alert()` in the codebase.

## Infrastructure — `infra`

| File | Role |
| :--- | :--- |
| `docker-compose.yml` | production-shaped skeleton: api + web, `SPRING_PROFILES_ACTIVE=prod`, no database service |
| `docker-compose.demo.yml` | overlay that adds `mysql:8.0` on `:3307`, injects datasource, JWT, mail and placeholder Google credentials, and moves the UI to `:4200` |
| `nginx/default.conf` | `/api/` → `api:8001`, `/ws/` with `Upgrade` headers and a 3600s read timeout, SPA `try_files` fallback |
| `seed/demo-data.sql` | three roles and three accounts, imported by hand ([setup](setup.md)) |

Both images are multi-stage: `maven:3.9.4-eclipse-temurin-17` → `eclipse-temurin:17-jre-alpine`,
and `node:18-alpine` → `nginx:alpine`. The web build output is served as static files, with no
runtime configuration step, which is why some service URLs are still absolute `localhost` values.
