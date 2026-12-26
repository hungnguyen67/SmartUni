# SmartUni — Hệ thống Quản lý Đại học

Web app quản lý đào tạo: chương trình & môn học, lớp học phần, thời khóa biểu, lịch thi, đăng ký môn, điểm danh và bảng điểm. Backend **Spring Boot 2.7 (Java 17)** + **Angular 15**, dữ liệu **MySQL**, đăng nhập JWT hoặc Google OAuth2, phân quyền `ADMIN` / `LECTURER` / `STUDENT`.

## Chạy nhanh

**Local dev** (cần MySQL 8, JDK 17, Node 18+ và file cấu hình ở mục [Cấu hình](#cấu-hình)):

```bash
cd backend  && mvn spring-boot:run              # API  http://localhost:8001
cd frontend && npm install && npm start         # UI   http://localhost:4200
```

Frontend dev dùng `proxy.conf.json` chuyển `/api/*` sang cổng `8001`.

**Docker** (2 container: backend + nginx phục vụ bản build Angular):

```bash
docker compose up --build -d                    # UI http://localhost, API http://localhost:8001
```

`docker-compose.yml` không kèm MySQL và chỉ đặt `SPRING_PROFILES_ACTIVE=prod`, nên cần thêm `docker-compose.override.yml` (đã gitignore) để trỏ DB và JWT:

```yaml
services:
  backend:
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://host.docker.internal:3306/smartuni
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: your_password
      JWT_SECRET: doi-thanh-chuoi-bi-mat-toi-thieu-32-ky-tu
      JWT_EXPIRATION: 86400000
```

## Tính năng

- **ADMIN** — `/dashboard`: người dùng, khoa, ngành, chương trình đào tạo, môn học, học kỳ, lớp hành chính, giảng viên, sinh viên, lớp học phần, thời khóa biểu, lịch thi.
- **LECTURER** — `/home`: lớp học phần được phân công (điểm danh theo buổi, nhập điểm CC/GK/CK, khóa bảng điểm khi còn thiếu đầu điểm), lớp hành chính, lịch thi của chính mình.
- **STUDENT** — `/home`: đăng ký môn, thời khóa biểu, chương trình đào tạo, bảng điểm theo học kỳ, lịch thi.
- Dùng chung: toast `FlashMessage` thay `alert/confirm`, sĩ số lớp cập nhật realtime qua WebSocket STOMP (`/ws` → `/topic/enrollment-updates`), quên/đổi mật khẩu, thông báo lỗi tiếng Việt từ server.

## Công nghệ

| Lớp | Thành phần |
| :--- | :--- |
| Backend | Java 17, Spring Boot `2.7.14`, Spring Security (JWT + OAuth2), Spring Data JPA, MySQL 8, Maven |
| Frontend | Angular `15.2`, TypeScript, Tailwind CSS `3.3`, RxJS, STOMP + SockJS |
| Triển khai | Docker multi-stage (Maven → JRE alpine; Node → nginx) |

## Cấu hình

`backend/src/main/resources/application.properties` **không có trong repo** (bị `.gitignore`), phải tự tạo:

```properties
server.port=8001
spring.datasource.url=jdbc:mysql://localhost:3306/smartuni
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

jwt.secret=doi-thanh-chuoi-bi-mat-toi-thieu-32-ky-tu
jwt.expiration=86400000
```

- `server.port=8001` là bắt buộc để khớp proxy và Docker; thiếu nó Spring chạy cổng `8080`.
- `jwt.secret` phải đủ **32 byte** (HS256); `jwt.expiration` tính bằng mili giây.
- Tùy chọn: `spring.security.oauth2.client.registration.google.*` cho đăng nhập Google, `spring.mail.*` cho gửi mã quên mật khẩu và email mời tài khoản.

`data.sql` cũng bị gitignore: schema do Hibernate tạo khi `ddl-auto=update`, nhưng **không có dữ liệu mẫu**. Lần chạy đầu cần tự thêm bảng `roles` (`ADMIN`, `LECTURER`, `STUDENT`) và một user admin trong bảng `users` với mật khẩu BCrypt để đăng nhập.

## Cổng & đường dẫn

| Thành phần | Địa chỉ |
| :--- | :--- |
| Backend API | `http://localhost:8001`, prefix `/api` (`/api/auth/login`, `/api/auth/forgot-password`, `/api/auth/reset-password`) |
| Frontend dev | `http://localhost:4200` (`/login`, `/home`, `/dashboard`, `/oauth2/redirect`) |
| Frontend Docker | `http://localhost` (nginx, cổng 80) |
| WebSocket | `http://localhost:8001/ws` (SockJS + STOMP) |

## Cấu trúc

```text
SmartUni/
├── backend/
│   ├── src/main/java/com/example/demo/
│   │   ├── config/       # Security, JWT filter, OAuth2 handler, WebSocket, exception handler
│   │   ├── controller/   # REST endpoints (auth, lớp, lịch, thi, điểm, người dùng…)
│   │   ├── dto/ model/ repository/ service/
│   │   └── DemoApplication.java
│   ├── Dockerfile        # Maven build → JRE alpine
│   └── pom.xml
├── frontend/
│   ├── src/app/components/{admin,user,...}   # trang theo vai trò
│   ├── src/app/shared/   # layout, flash-message, password-*, mini-calendar
│   ├── src/app/services/ # gọi API + WebSocket
│   ├── proxy.conf.json   # /api → localhost:8001
│   └── Dockerfile        # ng build → nginx
├── docker-compose.yml    # backend + frontend
└── README.md
```

## Lưu ý đã biết

- Chưa có test tự động (`backend/src/test` và các file `.spec.ts` không tồn tại) và chưa có workflow CI; các mục GitHub Actions / Docker Hub / `TEST_REPORT.md` trong README cũ không có trong repo.
- `SecurityConfig` (CORS) và `OAuth2AuthenticationSuccessHandler` hardcode `http://localhost:4200`; phải sửa trước khi deploy domain thật.
- Bốn route admin `knowledge-blocks`, `grades`, `reports`, `notifications` đang trỏ về `DashboardComponent` (chưa có trang riêng).
- `DatabaseUpgradeService` chạy câu lệnh MySQL đặc thù khi khởi động; trên DB rỗng nó chỉ ghi cảnh báo, không chặn app.

## Liên hệ

- **Tác giả:** Nguyễn Tuấn Hưng
- **Email:** hungnn91296@gmail.com
- **GitHub:** [hungnguyen67](https://github.com/hungnguyen67)
