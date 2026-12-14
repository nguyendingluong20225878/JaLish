# Tasks — Foundation

Chỉ đánh dấu Done sau khi có bằng chứng trong [evals.md](evals.md) và PR.

- [ ] T001 — Khóa SDK/runtime/image versions; README nêu lệnh setup và cách kiểm tra. Phụ thuộc: không.
- [ ] T002 — Tạo backend solution/project references đúng dependency graph; build và dependency test. Phụ thuộc: T001.
- [ ] T003 — Tạo Compose API/worker/Postgres/Mailpit + env example, không commit secret. Phụ thuộc: T002.
- [ ] T004 — Health/live, health/ready, migration đầu tiên và integration tests trên Postgres. Phụ thuộc: T003.
- [ ] T005 — OpenAPI, structured logging, correlation ID và startup validation. Phụ thuộc: T004.
- [ ] T006 — Tạo ReactJS web skeleton với learner/admin routes, PWA manifest, TypeScript, smoke build và test app shell. Phụ thuộc: T001.
- [ ] T007 — CI backend/frontend build, format, tests và kiểm tra secret; README local được kiểm chứng trên checkout sạch. Phụ thuộc: T004–T006.
- [ ] T008 — Đối chiếu trạng thái E0 với code/CI hiện tại, sửa evals và backend README đã cũ; ghi evidence và giới hạn, không chuyển các task cũ sang Done nếu thiếu review/gate. Phụ thuộc: bằng chứng từ 001–007.
- [ ] T009 — Kiểm Compose từ chối thiếu outbox key và chấp nhận key hợp lệ qua env tạm, không in giá trị hoặc đụng `infra/.env`; nối CI sau khi xác nhận gate. Phụ thuộc: T008.
- [ ] T010 — Chạy migration trên PostgreSQL thử nghiệm mới rồi chạy lại; CI kiểm restart API trên cùng database không đổi lịch sử Flyway/dữ liệu mẫu, readiness phục hồi. Phụ thuộc: T004.


> Đối chiếu 14/12/2026: chưa task nào đủ eval + review để tick; trạng thái từng task và việc cần người xem [012 assessment](../012-status-audit/assessment.md).
