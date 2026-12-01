# Workstream 004 — Auth browser và ownership

## Intent

Đưa local demo tới một đường xác thực thật có thể kiểm chứng: đăng ký, xác minh email, đăng nhập, refresh/logout, onboarding profile và ownership lấy từ danh tính server. Không dùng demo cookie làm bằng chứng cho bảo mật E1.

## Acceptance criteria của lát cắt đầu

- Contract browser theo [ADR 0004](../../docs/adr/0004-browser-auth-boundary.md) được ghi trước code; xung đột refresh token JSON/cookie được giải quyết rõ.
- PostgreSQL migration có user/profile/account token/refresh family/outbox với FK, unique và version; rollback/test trên DB thật. Không commit secret hoặc email cá nhân trong fixture/log.
- Register → verify → login → refresh rotation → logout chạy qua API local; retry email không tạo user thứ hai; token dùng lại thu hồi family; password được băm bằng PasswordEncoder chuẩn.
- `/users/me` lấy owner từ JWT, không nhận user ID từ client; test 401/403/IDOR, lockout/rate limit và CSRF cho browser write.
- OpenAPI, React client DTO, CI JDK 21 và Compose Mailpit smoke cùng phiên bản; lệnh/exit code/giới hạn ở `evals.md`.

## Ngoài phạm vi

Không cấp Editor/Publisher/Admin, không gửi email production, không deploy, không xuất/xóa tài khoản ở lát cắt đầu. E1 đầy đủ chỉ Done sau các gate còn lại theo system spec.
