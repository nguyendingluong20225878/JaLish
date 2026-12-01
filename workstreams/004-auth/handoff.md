# Handoff — 004 Auth

Ngày 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0004](../../docs/adr/0004-browser-auth-boundary.md).

Đã mở workstream và thêm migration V2 cho user/profile/role/token/outbox với integration tests PostgreSQL. Local Maven 15/15, Compose JDK 21 và demo smoke pass; Flyway V1–V4 thành công trên volume demo cũ. Docker image dùng Maven profile `image`, test profile `tests` mặc định vẫn chạy đủ. Không xóa dữ liệu, không tạo Admin và không thêm credential thật.

Còn mở: contract browser cookie/CSRF đối chiếu bảng API, token trong email outbox, provider production, quy trình cấp role, UI copy và toàn bộ Auth API/security gates. ADR 0004 Proposed. Không dùng schema này như bằng chứng E1 hoàn thành hoặc deploy production.

Nhánh `codex/004-auth-005-content`, [PR nháp #2](https://github.com/nguyendingluong20225878/JaLish/pull/2) trên nhánh nền của PR #1; [CI run 46617588436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46617588436) success 3/3 jobs. Chưa có review con người.

Bước tiếp theo: chốt ADR 0004, rồi làm T003 register/verify với PasswordEncoder và Mailpit local; kiểm outbox rollback, token không lộ log và rate limit trước khi mở login/refresh.
