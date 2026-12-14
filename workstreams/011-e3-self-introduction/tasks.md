# Tasks — E3

- [ ] T001 — Review brief/prototype/state inventory và screenshot/accessibility với người phụ trách UI.
- [ ] T002 — Chủ dự án làm Content owner: ghi tác giả, nguồn tham khảo và quyền theo từng thành phần tự biên soạn; Publisher khác tác giả xác nhận nghĩa EN/JA/provenance trước merge/học thử. Tiến độ 07/12/2026: Content owner đã ghi tác giả hiển thị, nguồn tham khảo và xác nhận quyền cho tám thành phần của [packet N5](self-introduction-n5-r1-packet.md); Publisher độc lập chưa duyệt nên T002 còn mở.
- [ ] T003 — Reviewer kỹ thuật độc lập xác nhận Auth/ownership, idempotency, `baseVersion`, race, 410 và rollback trên PostgreSQL trước merge/học thử.
- [ ] T004 — **In progress** trên `codex/015-e3-content-cms`: PR draft Content CMS riêng cho một unit/activity revision; migration, OpenAPI, client DTO và PostgreSQL tests cùng PR; fixture chỉ trong test. Không đánh dấu Done trước CI và review.
- [ ] T005a — **In progress**: PR draft learner GET riêng trên #12, Auth/profile `en → ja`, published-only, logical activity ID, no-answer response, progress khởi tạo chưa lưu; OpenAPI/client DTO/PG tests.
- [ ] T005b — **In progress** trên `codex/017-e3-attempt-progress` (xếp trên PR #13 `8a83279`): POST attempt/progress theo 2A/3A, V9, GET đọc progress đã commit, OpenAPI/client DTO, PG tests ownership/idempotency/baseVersion/race/410/rollback. Chưa Done: cần CI của SHA mới và reviewer kỹ thuật độc lập (T003).
- [ ] T006 — **In progress** trên `codex/018-e3-learning-ui` (xếp trên POST `8018296`): `/learn` nối Account → unit → MCQ → result → review bằng Auth/CSRF client hiện có, retry bền qua reload. Đã chạy Chrome E2E với Auth/API/PostgreSQL cô lập và kiểm page zoom 200% (xem [evals](evals.md)). Hai PR draft/CI, screen reader thực và review vẫn mở.

Chủ dự án đã quyết định 1A/2A/3A và được code thử trong PR draft; đây không phải bằng chứng T002/T003 đạt. Chưa có học liệu published cho learner. Hoàn thiện N5 theo gate nội dung rồi lần lượt N4 → N3 → N2, biên soạn/duyệt nội dung riêng từng level. Không đánh dấu task Done khi chưa có eval và reviewer theo operating model.

> Đối chiếu 14/12/2026: chưa task nào đủ eval + review để tick; trạng thái từng task và việc cần người xem [012 assessment](../012-status-audit/assessment.md).
