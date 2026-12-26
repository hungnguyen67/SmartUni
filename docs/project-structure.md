# Project structure

Monorepo layout, one folder per deliverable, infrastructure kept out of the app folders.

```
SmartUni/
├─ apps/
│  ├─ api/                        Spring Boot 2.7 · Java 17 (Maven)
│  │  ├─ pom.xml
│  │  ├─ Dockerfile               multi-stage: Maven → JRE alpine
│  │  └─ src/main/
│  │     ├─ java/com/smartuni/
│  │     │  ├─ SmartUniApplication.java
│  │     │  ├─ common/            cross-cutting, no business rules
│  │     │  │  ├─ config/         GlobalExceptionHandler, WebSocketConfig
│  │     │  │  ├─ exception/      ApiException
│  │     │  │  └─ service/        DatabaseUpgradeService, EmailService
│  │     │  ├─ identity/          users, roles, JWT, OAuth2
│  │     │  │  ├─ domain/  repository/  service/  dto/  web/
│  │     │  │  └─ security/       SecurityConfig, JwtAuthenticationFilter, OAuth2 handler
│  │     │  ├─ academic/          faculties, majors, programs, subjects, semesters, classes
│  │     │  ├─ people/            student and lecturer profiles
│  │     │  ├─ course/            course sections, registration, timetable
│  │     │  ├─ attendance/        attendance sessions and records
│  │     │  └─ exam/              exam slots, schedules, room and student assignment
│  │     └─ resources/
│  └─ web/                        Angular 15 · Tailwind · TypeScript
│     ├─ angular.json             project name: smartuni-web
│     ├─ Dockerfile               multi-stage: Node → nginx
│     └─ src/app/
│        ├─ app.module.ts         routing + declarations
│        ├─ core/                 singletons, no UI
│        │  ├─ auth/              guard, interceptor, auth.service
│        │  └─ services/          one service per backend resource
│        ├─ shared/               reusable UI, no feature knowledge
│        │  ├─ components/        flash-message, mini-calendar, password-input, password-checklist
│        │  └─ layouts/           dashboard-layout, user-layout
│        └─ features/             one folder per role-facing area
│           ├─ auth/              login, forgot, reset, change password
│           ├─ admin/             dashboard + 11 admin screens
│           └─ student/           registration, schedule, curriculum, grades, exams…
├─ infra/
│  ├─ docker-compose.yml          api:8001 + web:80
│  └─ nginx/default.conf          /api and /ws proxy, SPA fallback
├─ docs/
│  ├─ banner.svg                  README hero
│  └─ project-structure.md        this file
├─ README.md
└─ .gitignore
```

## Backend conventions

Packages are grouped by **feature**, and inside a feature by **layer**:

| Package | Holds | Rule |
| :--- | :--- | :--- |
| `domain` | JPA entities, enums, composite keys | no Spring annotations beyond JPA |
| `repository` | `JpaRepository` interfaces | one per aggregate root; custom queries live here |
| `service` | business rules, transactions | may call other features' services and repositories |
| `dto` | request/response shapes | never returned as entities; mapping happens in the service |
| `web` | `@RestController` | HTTP only: no business logic, no direct repository access |

Rules that keep the split honest:

- **A feature never imports another feature's `repository` or `domain` internals for writing.** Read-only cross-feature access goes through that feature's `service`.
- `common/` must not import any feature; if it needs to, the class belongs to the feature.
- A controller stays under ~200 lines. When it grows, the logic moves to the service — that is why `ClassController` and `AttendanceSubmitDTO` already exist without a dedicated service.
- Enum values that clients send as strings (`Major.Status`, `AttendanceStatus`) stay in `domain`; the DTO converts them.

### Feature map

| Feature | Domain concepts |
| :--- | :--- |
| `identity` | User, Role, PasswordResetToken, JWT filter, OAuth2 handler |
| `academic` | Faculty, Major, KnowledgeBlock, Curriculum, Subject (+ equivalents/prerequisites), Semester, AdministrativeClass |
| `people` | StudentProfile, LecturerProfile |
| `course` | CourseClass, CourseRegistration, ClassSchedulePattern, ClassScheduleInstance |
| `attendance` | Attendance, AttendanceSession, AttendanceStatus |
| `exam` | ExamSlot, ExamSchedule, ExamScheduleRoom, ExamSlotRoom, ExamStudentAssignment |

## Frontend conventions

- `core/` — providers used once per app (`providedIn: 'root'` services, guards, interceptors). Nothing here imports from `features/`.
- `shared/` — dumb components and layouts. Inputs/outputs only; no service calls.
- `features/<area>/<screen>/` — one folder per screen, holding `.component.ts` and `.component.html` side by side.
- Imports are relative on purpose: no path aliases, so moving a file only needs its own folder fixed.

## Adding a feature (both sides)

1. **API** — create `com/smartuni/<feature>/{domain,repository,service,dto,web}`, add the entity, then the repository, then the service, then the controller.
2. **Web** — add `core/services/<feature>.service.ts`, then `features/<role>/<screen>/`.
3. Register the component in `app.module.ts` (declarations + route).
4. If the screen is admin-only, keep the route under `/dashboard`; student and lecturer screens go under `/home`.

## Infra

`docker compose -f infra/docker-compose.yml up --build` builds both apps from `apps/` and puts nginx in front:

- `/api/*` → `api:8001`
- `/ws/*` → `api:8001` with WebSocket upgrade headers
- everything else → SPA `index.html`

The nginx proxy makes the UI same-origin, so the hardcoded `http://localhost:8001` URLs in some services are only needed for `ng serve` development; they should be replaced by `/api` when the app is deployed behind this proxy.

## Migration notes

- History is preserved: `backend/` → `apps/api/`, `frontend/` → `apps/web/` were recorded as renames.
- Java package root changed `com.example.demo` → `com.smartuni`; `DemoApplication` → `SmartUniApplication`. Maven coordinates are now `com.smartuni:smartuni-api`.
- The Angular project key changed `frontend` → `smartuni-web` (build output `dist/smartuni-web`).
- Still to do, and deliberately out of scope for a layout change: no automated tests, no CI, and the Docker path needs a real MySQL service plus a domain before it is production-ready.
