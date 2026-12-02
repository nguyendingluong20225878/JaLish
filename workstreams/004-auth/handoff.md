# Handoff — 004 Auth

Ngày 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0004](../../docs/adr/0004-browser-auth-boundary.md).

Đã mở workstream và thêm migration V2 cho user/profile/role/token/outbox với integration tests PostgreSQL. Local Maven 15/15, Compose JDK 21 và demo smoke pass; Flyway V1–V4 thành công trên volume demo cũ. Docker image dùng Maven profile `image`, test profile `tests` mặc định vẫn chạy đủ. Không xóa dữ liệu, không tạo Admin và không thêm credential thật.

Còn mở: implementation cookie/CSRF/JWT và email outbox theo ADR 0004 đã Accepted, provider/secret manager production, quy trình cấp role, UI và toàn bộ Auth API/security gates. Không dùng ADR/schema này như bằng chứng E1 hoàn thành hoặc deploy production.

Nhánh `codex/004-auth-005-content`, [PR nháp #2](https://github.com/nguyendingluong20225878/JaLish/pull/2) trên nhánh nền của PR #1; [CI run 46617588436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46617588436) success 3/3 jobs. Chưa có review con người.

Bước tiếp theo: làm T003 register/verify với PasswordEncoder và Mailpit local; kiểm outbox rollback, mã hóa token, token không lộ log và rate limit trước khi mở login/refresh. Mọi thay đổi API/schema phải kèm OpenAPI, client DTO, test và spec trong cùng PR.

## Cập nhật 02/12/2026

Đã code register/verify/Mailpit, login/JWT/refresh/logout/CSRF và `/users/me`, React account UI và DTO; bằng chứng chi tiết trong `evals.md`. Local backend 21/21, Compose/Mailpit smoke và web test/build pass. Chưa Done vì browser screenshot/accessibility và security review độc lập chưa có. Quy trình production key/provider/role vẫn chờ quyết định.

CI của code ở commit `22ac5ae` đã xanh 3/3 jobs ([run 46836768707](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46836768707)); các gate còn mở là screenshot/accessibility, security review độc lập và quyết định production.
