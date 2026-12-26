<div align="center">
  <img src="docs/banner.svg" alt="SmartUni — Hệ thống quản lý đại học" width="100%">
</div>

<h3 align="center">Đào tạo · Lớp học phần · Lịch thi · Điểm danh · Bảng điểm</h3>

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-orange">
  <img alt="Spring Boot 2.7.14" src="https://img.shields.io/badge/Spring%20Boot-2.7.14-6DB33F">
  <img alt="Angular 15.2" src="https://img.shields.io/badge/Angular-15.2-DD0031">
  <img alt="MySQL 8" src="https://img.shields.io/badge/MySQL-8.0-4479A1">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-compose-2496ED">
</p>

## Chạy nhanh

```bash
# Cần: JDK 17 · Node 18.x · MySQL 8
mysql -u root -p -e "CREATE DATABASE smartuni CHARACTER SET utf8mb4"
# tạo backend/src/main/resources/application.properties (mẫu ngay bên dưới)

cd backend  && mvn spring-boot:run        # API  http://localhost:8001
cd frontend && npm install && npm start   # UI   http://localhost:4200
```

```properties
server.port=8001
spring.datasource.url=jdbc:mysql://localhost:3306/smartuni
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
jwt.secret=chuoi-bi-mat-toi-thieu-32-ky-tu
jwt.expiration=86400000
```

> `application.properties` và `data.sql` bị `.gitignore`, nên bản clone sạch không có cấu hình lẫn dữ liệu mẫu — xem [Tài khoản đầu tiên](#tài-khoản-đầu-tiên).

## Ba vai trò

| Vai trò | Màn hình | Làm được gì |
| :--- | :--- | :--- |
| `ADMIN` | `/dashboard` | Người dùng, khoa, ngành, chương trình đào tạo, môn học, học kỳ, lớp hành chính, giảng viên, sinh viên, lớp học phần, thời khóa biểu, lịch thi |
| `LECTURER` | `/home` | Điểm danh từng buổi, nhập CC/GK/CK, khóa bảng điểm, xem lớp và ca thi được phân công |
| `STUDENT` | `/home` | Đăng ký/hủy môn, thời khóa biểu, chương trình đào tạo, bảng điểm, lịch thi |

## Điểm nhấn

- **Không khóa được điểm khi thiếu đầu điểm** — ràng buộc nằm ở backend, không chỉ ẩn nút trên UI.
- **Sĩ số lớp realtime** — sinh viên đăng ký/hủy, danh sách của giảng viên tự cập nhật qua WebSocket `/topic/enrollment-updates`.
- **Không còn `alert()`** — toàn bộ thông báo đi qua toast `FlashMessage`, tiếng Việt, không chặn thao tác.

## Công nghệ

**Backend** Java 17 · Spring Boot 2.7.14 · Spring Security (JWT, Google OAuth2) · Spring Data JPA · MySQL 8
**Frontend** Angular 15.2 · Tailwind CSS 3.3 · RxJS · STOMP + SockJS
**Đóng gói** Docker multi-stage: Maven → JRE alpine, Node → nginx

## Sự cố thường gặp

- `Could not resolve placeholder 'jwt.secret'` → chưa có `application.properties` hoặc thiếu `jwt.secret` (≥ 32 ký tự).
- API gọi `:8001` nhưng app chạy `:8080` → thiếu `server.port=8001`.
- `blocked by CORS policy` → UI phải mở ở `http://localhost:4200`, đây là origin duy nhất được `SecurityConfig` cho phép.

## Lưu ý

- **Docker chưa chạy được như sản phẩm:** nginx không proxy `/api` và CORS chỉ mở `localhost:4200`; cần thêm `location /api` + domain thật.
- Nhiều service còn hardcode `http://localhost:8001`, redirect OAuth2 hardcode `localhost:4200` → chưa deploy được sang domain khác nếu không sửa.
- Chưa có test tự động/CI; bốn route admin `knowledge-blocks`, `grades`, `reports`, `notifications` mới là placeholder.

## Tài khoản đầu tiên

```sql
INSERT INTO roles (name, description) VALUES
  ('ADMIN','Quản trị'), ('LECTURER','Giảng viên'), ('STUDENT','Sinh viên');
```

Thêm một user trong `users` với mật khẩu BCrypt (`new BCryptPasswordEncoder().encode("Admin@123")`) và `role_id` của `ADMIN`, rồi đăng nhập ở `/login`.

---

<p align="center">
  <b>Nguyễn Tuấn Hưng</b> · hungnn91296@gmail.com · <a href="https://github.com/hungnguyen67">github.com/hungnguyen67</a><br>
  <sub>Báo lỗi hoặc đề xuất tính năng tại <a href="https://github.com/hungnguyen67/SmartUni/issues">Issues</a></sub>
</p>
