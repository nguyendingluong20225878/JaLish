# Tasks — E3

- [ ] T001 — Review brief/prototype/state inventory và screenshot/accessibility với người phụ trách UI.
- [ ] T002 — Chủ dự án làm Content owner: ghi tác giả, nguồn tham khảo và quyền theo từng thành phần tự biên soạn; Publisher khác tác giả xác nhận nghĩa EN/JA/provenance trước merge/học thử.
- [ ] T003 — Reviewer kỹ thuật độc lập xác nhận Auth/ownership, idempotency, `baseVersion`, race, 410 và rollback trên PostgreSQL trước merge/học thử.
- [ ] T004 — **In progress** trên `codex/015-e3-content-cms`: PR draft Content CMS riêng cho một unit/activity revision; migration, OpenAPI, client DTO và PostgreSQL tests cùng PR; fixture chỉ trong test. Không đánh dấu Done trước CI và review.
- [ ] T005a — **In progress**: PR draft learner GET riêng trên #12, Auth/profile `en → ja`, published-only, logical activity ID, no-answer response, progress khởi tạo chưa lưu; OpenAPI/client DTO/PG tests.
- [ ] T005b — Sau GET: PR POST attempt/progress theo 2A/3A với PG ownership/idempotency/baseVersion/race/410/rollback tests.
- [ ] T006 — Sau POST: nối Auth Account đến unit, browser E2E và review độc lập trong PR tiếp theo.

Chủ dự án đã quyết định 1A/2A/3A và được code thử trong PR draft; đây không phải bằng chứng T002/T003 đạt. Chưa có học liệu published cho learner. Hoàn thiện N5 theo gate nội dung rồi lần lượt N4 → N3 → N2, biên soạn/duyệt nội dung riêng từng level. Không đánh dấu task Done khi chưa có eval và reviewer theo operating model.
