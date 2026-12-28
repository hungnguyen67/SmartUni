# Setup

[← Back to the README](../README.md)

## What you need

**JDK 17 · Maven 3.8+ · Node 18.x · MySQL 8**

There is no `mvnw` in the repository, so Maven has to be installed and on `PATH`.
Angular 15 also still builds on Node 16, but the web image uses `node:18-alpine`, so 18 is
the version that is actually tested.

## 1 · Database

```bash
mysql -u root -p -e "CREATE DATABASE smartuni CHARACTER SET utf8mb4"
```

Only the database has to exist. Tables are created by Hibernate on the first API start
(`spring.jpa.hibernate.ddl-auto=update`).

## 2 · API config

`application.properties` is gitignored, and so is the directory that holds it, so create the
directory as well:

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

Two hard requirements, both enforced at startup:

- `jwt.secret` must be at least 32 characters, otherwise JJWT rejects it.
- Both Google placeholders must be present, otherwise the OAuth2 filter chain cannot be built
  and the application fails with a missing `ClientRegistrationRepository`.

## 3 · Run

From the repository root, one process per terminal:

```bash
# terminal A — API  http://localhost:8001
cd apps/api && mvn spring-boot:run

# terminal B — UI   http://localhost:4200
cd apps/web && npm install && npm start
```

`npm start` runs `ng serve --proxy-config proxy.conf.json`, which forwards `/api/*` to
`http://localhost:8001`, so the dev server stays same-origin and CORS does not apply.
`SecurityConfig` only allows `http://localhost:4200` anyway — open the UI on that port, not on
`127.0.0.1:4200`.

## 4 · First account

`infra/seed/demo-data.sql` is the ready-made path: three roles plus one account per role,
password `Demo@123`.

| Email | Role |
| :--- | :--- |
| `admin@smartuni.edu.vn` | ADMIN |
| `lecturer@smartuni.edu.vn` | LECTURER |
| `student@smartuni.edu.vn` | STUDENT |

To start from hand-written data instead:

```sql
INSERT INTO roles (name, description) VALUES
  ('ADMIN','Administrator'), ('LECTURER','Lecturer'), ('STUDENT','Student');
```

Then insert a row in `users` with a BCrypt hash
(`new BCryptPasswordEncoder().encode("Admin@123")`) and the `ADMIN` `role_id`, and sign in at
`/login`.

## Docker demo

Three containers — MySQL, API, UI — with nginx proxying `/api` and `/ws` to the API.

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.demo.yml up -d --build
```

The UI is on `:4200`, the API is also published on `:8001`, MySQL on `:3307` (root password
`smartuni`). The database starts empty: Hibernate creates the tables when the API boots, and
only after that can the demo rows be imported — nothing mounts the seed automatically, because
`docker-entrypoint-initdb.d` runs before Hibernate has created anything.

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.demo.yml \
  exec -T db mysql -uroot -psmartuni smartuni < infra/seed/demo-data.sql
```

Stop and wipe:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.demo.yml down -v
```

The overlay is for local demos only: it publishes the root password and a fixed `JWT_SECRET`,
and it serves plain HTTP with no domain.
