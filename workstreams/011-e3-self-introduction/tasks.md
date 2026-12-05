# Tasks — E3

- [ ] T001 — Review brief/prototype/state inventory và screenshot/accessibility với người phụ trách UI.
- [ ] T002 — Content owner xác nhận reviewer Publisher khác tác giả, đúng nghĩa EN/JA, provenance và quyền của học liệu tự soạn/từng asset ngoài; ghi bằng chứng trong checklist.
- [ ] T003 — Auth/kiến trúc reviewer xác nhận contract ownership, idempotency, `baseVersion`, race, 410 và kế hoạch rollback PostgreSQL trước code.
- [ ] T004 — Sau T002/T003: PR Content CMS nhỏ cho một unit/activity revision; migration, OpenAPI, client DTO và PostgreSQL tests cùng PR.
- [ ] T005 — Sau T004: PR learner GET/attempt/progress theo 2A/3A với PG ownership/race/rollback tests.
- [ ] T006 — Nối Auth Account đến unit, browser E2E và review độc lập trong PR tiếp theo.

Chủ dự án đã quyết định 1A/2A/3A trong ADR 0006; đây không phải bằng chứng T002/T003 đạt. Không đánh dấu task Done khi chưa có eval và reviewer theo operating model.
