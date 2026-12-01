# Plan — 004 Auth

1. Đối chiếu spec và mở ADR 0004; khóa contract browser, threat cases, rollback và câu hỏi cần chủ dự án chốt.
2. Migration auth và integration tests PostgreSQL thật cho uniqueness, token hash, expiry, rollback/outbox; không chạm bảng `demo_*`.
3. Application/domain contract, Infrastructure adapter và API/Swagger. Spring Security PasswordEncoder, JWT validation, CSRF/rate limit; không tự viết password hash/JWT parser.
4. React client/profile flow theo UI guide; kiểm screenshot, keyboard, screen reader, mobile và trạng thái lỗi trước Done.
5. Compose Mailpit local + smoke; CI JDK 21, security/ownership/reuse/fault tests, secret scan. Docker image kích hoạt Maven profile `image` để loại dependency test khỏi package; job Maven test dùng profile `tests` mặc định và chạy đầy đủ. Ghi link và giới hạn.

Rollback: hoàn nguyên API/UI; migration mới dùng cách expand và không xóa user/credential thật. Vì chưa production, rollback local chỉ trên DB fixture kiểm thử; không xóa volume người dùng.
