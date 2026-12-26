# SmartUni

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.14-6DB33F)
![Angular](https://img.shields.io/badge/Angular-15.2-DD0031)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Docker](https://img.shields.io/badge/Docker-compose-2496ED)

Hệ thống quản lý đại học: chương trình đào tạo, lớp học phần, thời khóa biểu, lịch thi, đăng ký môn, điểm danh và bảng điểm. Một backend **Spring Boot** + **MySQL**, một frontend **Angular** + **Tailwind**, ba vai trò `ADMIN` / `LECTURER` / `STUDENT`, đăng nhập JWT hoặc Google OAuth2.

- **Một nguồn dữ liệu đào tạo:** khoa, ngành, môn học, khung chương trình, học kỳ và lớp học phần liên kết với nhau thay vì quản lý rời rạc.
- **Nghiệp vụ có ràng buộc:** không khóa được bảng điểm khi còn thiếu đầu điểm CC/GK/CK; giảng viên chỉ thấy lớp và ca thi được phân công.
- **Phản hồi tức thời:** toast `FlashMessage` thay `alert/confirm`; sĩ số lớp cập nhật realtime qua WebSocket khi sinh viên đăng ký/hủy.

## Yêu cầu

| Thành phần | Phiên bản |
| :--- | :--- |
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 18.x — Angular 15 chưa hỗ trợ Node 20/22 |
| MySQL | 8.0+ |
| Docker | 20.10+ (tùy chọn) |

## Chạy nhanh

```bash
# 1. Tạo database
mysql -u root -p -e "CREATE DATABASE smartuni CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2. Tạo backend/src/main/resources/application.properties (xem mục Cấu hình), rồi:
cd backend  && mvn spring-boot:run

# 3. Terminal khác
cd frontend && npm install && npm start
```

Mở <http://localhost:4200> — frontend dev dùng `proxy.conf.json` chuyển `/api/*` sang backend `:8001`.

## Cấu hình

`application.properties` **không có trong repo** (bị `.gitignore`), phải tự tạo:

```properties
server.port=8001
spring.datasource.url=jdbc:mysql://localhost:3306/smartuni?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

jwt.secret=chuoi-bi-mat-toi-thieu-32-ky-tu
jwt.expiration=86400000
```

| Thuộc tính | Bắt buộc | Ghi chú |
| :--- | :---: | :--- |
| `server.port` | ✅ | Phải là `8001` để khớp proxy và `course-class`/`auth` service; thiếu thì Spring chạy `8080` |
| `spring.datasource.*` | ✅ | MySQL 8; `ddl-auto=update` để Hibernate tạo bảng lần đầu |
| `jwt.secret` | ✅ | Tối thiểu 32 byte (HS256); thiếu sẽ lỗi `Could not resolve placeholder 'jwt.secret'` |
| `jwt.expiration` | ✅ | Mili giây, ví dụ `86400000` = 1 ngày |
| `spring.security.oauth2.client.registration.google.*` | — | Chỉ cần nếu dùng nút đăng nhập Google |
| `spring.mail.*` | — | Chỉ cần cho quên mật khẩu và email mời tài khoản |

## Tài khoản đầu tiên

Repo không kèm `data.sql` (cũng bị ignore) nên **không có dữ liệu mẫu**. Sau khi Hibernate tạo bảng, thêm role và một admin:

```sql
INSERT INTO roles (name, description) VALUES
  ('ADMIN', 'Quản trị'), ('LECTURER', 'Giảng viên'), ('STUDENT', 'Sinh viên');
```

Mật khẩu trong bảng `users` phải là chuỗi BCrypt (strength 10), ví dụ sinh bằng `new BCryptPasswordEncoder().encode("Admin@123")` trong một test/CLI nhỏ, rồi insert user với `role_id` của `ADMIN`.

## Docker

```bash
docker compose up --build -d     # UI http://localhost, API http://localhost:8001
```

⚠️ Image build được nhưng **chưa dùng được như sản phẩm**: nginx không proxy `/api`, và `SecurityConfig` chỉ cho CORS `http://localhost:4200` trong khi một số service gọi thẳng `http://localhost:8001`. Muốn chạy bằng Docker cần thêm `location /api { proxy_pass http://backend:8001; }` và mở CORS theo domain thật. Ngoài ra compose không kèm MySQL, phải truyền `SPRING_DATASOURCE_*`, `JWT_SECRET` qua `docker-compose.override.yml`.

## Tính năng

- **ADMIN** `/dashboard` — người dùng, khoa, ngành, chương trình đào tạo, môn học, học kỳ, lớp hành chính, giảng viên, sinh viên, lớp học phần, thời khóa biểu, lịch thi.
- **LECTURER** `/home` — lớp học phần được phân công: điểm danh theo buổi, nhập CC/GK/CK, khóa bảng điểm khi đủ đầu điểm; lớp hành chính; ca thi của chính mình.
- **STUDENT** `/home` — đăng ký/hủy môn, thời khóa biểu, chương trình đào tạo, bảng điểm theo học kỳ, lịch thi.
- **Chung** — JWT + Google OAuth2, quên/đổi mật khẩu, thông báo lỗi tiếng Việt từ server, responsive bằng Tailwind.

## Kiến trúc

```text
Angular 15 (4200) --/api--> Spring Security (JWT) --> Controller --> Service --> JPA --> MySQL 8
Angular 15 <--STOMP /ws--> broker /topic/enrollment-updates  (sĩ số lớp realtime)
```

| Lớp | Thành phần |
| :--- | :--- |
| Backend | Java 17, Spring Boot `2.7.14`, Spring Security (JWT, OAuth2), Spring Data JPA, Maven |
| Frontend | Angular `15.2`, TypeScript, Tailwind CSS `3.3`, RxJS, STOMP + SockJS |
| Hạ tầng | Docker multi-stage (Maven → JRE alpine, Node → nginx) |

## Cổng & endpoint

| Thành phần | Địa chỉ |
| :--- | :--- |
| Backend API | `http://localhost:8001/api` — `/auth/login`, `/auth/forgot-password`, `/auth/reset-password` |
| Frontend dev | `http://localhost:4200` — `/login`, `/home`, `/dashboard`, `/oauth2/redirect` |
| WebSocket | `http://localhost:8001/ws` (SockJS + STOMP) |

## Cấu trúc

```text
backend/   config/ (Security, JWT, OAuth2, WebSocket) · controller/ · service/ · repository/ · model/ · dto/
frontend/  src/app/components/{admin,user} · shared/ (layout, flash-message, password-*, mini-calendar) · services/
           proxy.conf.json · angular.json · tailwind.config.js
docker-compose.yml
```

## Xử lý sự cố

| Hiện tượng | Nguyên nhân thường gặp |
| :--- | :--- |
| `Could not resolve placeholder 'jwt.secret'` | Chưa tạo `application.properties` hoặc thiếu `jwt.*` |
| API gọi `:8001` nhưng app chạy `:8080` | Thiếu `server.port=8001` |
| `blocked by CORS policy` | UI mở ở cổng/domain khác `http://localhost:4200` |
| `Communications link failure` | MySQL chưa chạy, sai URL hoặc sai mật khẩu |
| Đăng nhập đúng vẫn 401/403 | Token hết hạn, hoặc `roles.name` không phải `ADMIN`/`LECTURER`/`STUDENT` |
| Docker: đăng nhập báo lỗi mạng | nginx thiếu proxy `/api` + CORS chưa mở (xem mục Docker) |

## Giới hạn đã biết

- Chưa có test tự động (`backend/src/test` và `*.spec.ts` không tồn tại) và chưa có CI.
- API base URL không thống nhất: nhiều service hardcode `http://localhost:8001`, số khác dùng `/api` tương đối; redirect OAuth2 cũng hardcode `localhost:4200`.
- Bốn route admin `knowledge-blocks`, `grades`, `reports`, `notifications` đang trỏ về `DashboardComponent`.
- Schema do Hibernate tự sinh (`ddl-auto`), chưa có migration (Flyway/Liquibase); `DatabaseUpgradeService` chạy câu lệnh MySQL đặc thù mỗi lần khởi động và chỉ ghi cảnh báo nếu bảng chưa có.

## Đóng góp

Tạo nhánh `feature/<ten-tinh-nang>`, commit theo phạm vi rõ ràng, mở Pull Request kèm mô tả thay đổi và ảnh chụp màn hình nếu có thay đổi UI. Báo lỗi qua [Issues](https://github.com/hungnguyen67/SmartUni/issues).

## Liên hệ

**Nguyễn Tuấn Hưng** · hungnn91296@gmail.com · [github.com/hungnguyen67](https://github.com/hungnguyen67)
