# Tasks — DB outage error

- [ ] T001 — Contract và ADR đề xuất; chốt phạm vi exception.
- [ ] T002 — Backend map lỗi dependency thành 503 và mô tả OpenAPI.
- [ ] T003 — Client DTO và outage eval kiểm 503/body/retry cùng event ID.
- [ ] T004 — Chạy backend/frontend/Compose gates, ghi bằng chứng và review.
- [ ] T005 — Sửa vi phạm ranh giới API → Application trong error mapping: Infrastructure phân loại lỗi DB, Application chứa exception trung lập, ArchUnit chặn Spring DAO/transaction ở API; chạy lại contract và CI.

Chỉ đánh dấu Done sau eval và review diff PR theo operating model. Workstream 002 có gate/review riêng.

**Tiến độ 01/12/2026:** T001–T004 đã có diff và local eval pass; giữ trạng thái chờ review ADR/contract và remote CI, chưa đánh dấu Done.

**CI/PR 01/12/2026:** PR #1 draft ở commit `a411991`; remote Temurin 21/PostgreSQL, frontend và Compose outage gates pass. Giữ T001–T004 chưa đánh dấu Done vì ADR 0003/contract chưa được người phụ trách review.

**Quyết định 01/12/2026:** Chủ dự án chấp nhận ADR 0003 và contract 503 cho local demo; [PR run 46603941685](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603941685) trên `879ad42` cũng success. T001–T004 tiếp tục chờ review diff PR #1 theo operating model; chưa đánh dấu Done.

**CI sau review kỹ thuật:** [PR run 46608468011](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46608468011) trên `43e00d7` success cả ba job, gồm contract outage. T005 đã được kiểm trên PostgreSQL thật và JDK 21 remote; T001–T005 chưa Done vì PR #1 chưa có review diff độc lập.

> Đối chiếu 14/12/2026: chưa task nào đủ eval + review để tick; trạng thái từng task và việc cần người xem [012 assessment](../012-status-audit/assessment.md).
