# HTTP API

[← Back to the README](../README.md)

Base URL in development: `http://localhost:8001`. Through nginx in the container stack: same
origin as the UI, under `/api`. JSON in, JSON out, no versioning.

## Auth

| Route | Body | Returns |
| :--- | :--- | :--- |
| `POST /api/auth/login` | `{ email, password }` | `{ token, message, user: { id, email, name, role, avatar } }` |
| `POST /api/auth/forgot-password` | `{ email }` | Always `200` with a neutral message — it does not reveal whether the address exists |
| `POST /api/auth/reset-password` | `{ email, code, password }` | `200`, or `400` on a bad or expired code |

Send the token back as `Authorization: Bearer <token>`. `jwt.expiration` is milliseconds, so the
86400000 in the sample config is one day.

`SecurityConfig` leaves `/api/auth/**`, `/oauth2/**`, `/login/**` and `/ws/**` open and requires
authentication for everything else. Google OAuth2 is wired (`/oauth2/**` →
`OAuth2AuthenticationSuccessHandler` → `/login` on the UI), but email and password is the path
the demo uses.

## Endpoints

| Controller | Base path | Routes |
| :--- | :--- | :--- |
| `AuthController` | `/api/auth` | `login`, `forgot-password`, `reset-password` |
| `ProfileController` | `/api/profile` | `GET`, `PUT` (own profile), `PUT /change-password` |
| `UserManagementController` | `/api/admin` | `GET /users`, `POST /users`, `DELETE /users/{id}`, `GET /roles` — the only `@PreAuthorize("hasRole('ADMIN')")` in the codebase |
| `FacultyController` | `/api/faculties` | list, `GET /{id}`, create, `PUT /{id}`, `DELETE /{id}` |
| `MajorController` | `/api/majors` | same CRUD shape |
| `SubjectController` | `/api/subjects` | same CRUD shape |
| `SemesterController` | `/api/semesters` | same CRUD shape |
| `ClassController` | `/api/classes` | administrative classes: list, `GET /advisor/{userId}`, create, `PUT /{id}`, `DELETE /{id}` |
| `CurriculumController` | `/api/curriculums` | `GET /{id}`, `GET /major/{majorId}`, `GET /{id}/details`, `GET /subjects`, plus knowledge blocks and curriculum-subject links |
| `LecturerController` | `/api/lecturers` | list, create, `PUT /{id}`, `DELETE /{id}` |
| `StudentController` | `/api/students` | list, create, `PUT /{id}`, `DELETE /{id}`, `GET /enrollment-years` |
| `CourseClassController` | `/api/course-classes` | list, `GET /lecturer/{lecturerId}`, `GET /details`, `GET /analysis` (demand vs capacity), `POST /batch`, `POST /auto-batch`, `PUT /{id}`, `PUT /{id}/status`, `DELETE /{id}` |
| `CourseRegistrationController` | `/api/registrations` | `GET /student/{studentId}`, `GET /student/{studentId}/semester/{semesterId}`, `GET /class/{classId}`, `PUT /batch-save`, `PUT /lock/{classId}`, create, `DELETE /{id}` |
| `ScheduleController` | `/api/schedules` | weekly patterns (`POST /patterns/{classId}`, `POST /patterns/{classId}/bulk`, `PATCH /patterns/{patternId}`, three `DELETE` scopes), `POST /generate/{classId}`, `GET /class/{classId}`, `GET /conflicts/{classId}`, student and lecturer timetables, `GET /sessions/{instanceId}` |
| `ScheduleController` (attendance) | `/api/schedules/attendance` | `POST /open`, `POST /manual`, `POST /self`, `POST /finalize` |
| `ExamScheduleController` | `/api/admin/exam-schedules` | list, create, `POST /auto-arrange`, `GET /{id}/details`, `PUT /{id}`, `DELETE /{id}`, `GET /assigned-student-codes`, `GET /assigned-keys` |
| `UserExamScheduleController` | `/api/user/exam-schedules` | `GET /student/{studentId}`, `GET /lecturer/{lecturerId}` |

## Realtime

STOMP over SockJS at `/ws`, broker prefix `/topic`. `CourseRegistrationService` publishes
`REGISTERED` / `DROPPED` to `/topic/enrollment-updates`, and `websocket.service.ts` subscribes to
that topic so a lecturer's roster refreshes without polling.

## Errors

`GlobalExceptionHandler` maps `ApiException` to its own status and any other `RuntimeException` to
`500` with the exception message as the body. Services throw `RuntimeException("Không tìm thấy …")`
in the Vietnamese message style used across the codebase, so a missing record surfaces as a `500`
rather than a `404`.

## What is not enforced

Only the admin user-management controller checks a role. Everything else is
`anyRequest().authenticated()`: a valid JWT of any role can call any endpoint, and the Angular
route guards (`AuthGuard` + `data.role`) are what keep students out of admin screens in the UI.
`PUT /api/registrations/lock/{classId}` also accepts a class whose students still lack scores —
the three-component check lives in the client.
