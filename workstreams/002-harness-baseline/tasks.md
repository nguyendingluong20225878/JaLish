# Tasks — Harness baseline

- [ ] T001 — Đánh giá trạng thái nguồn quyết định, code, evals và CI; có file `assessment.md`.
- [ ] T002 — Đưa readiness query sau interface Application mà không đổi HTTP contract.
- [ ] T003 — Thêm architecture test chạy trong Maven test; xác nhận bắt các dependency đã định nghĩa.
- [ ] T004 — Chạy backend PostgreSQL tests, gate kiến trúc và kiểm diff; ghi lệnh/kết quả/giới hạn.
- [ ] T005 — Tạo và chạy phép kiểm lặp lại được cho độ trễ readiness khi DB dừng: API trực tiếp và web proxy, status/body/timeout/exit code, luôn phục hồi DB; đo trước/sau sửa và kiểm request học/review.
- [ ] T006 — Tránh hai run CI song song cho cùng commit nhánh PR: chỉ chạy `push` trên `main`, giữ `pull_request` và xác nhận run PR sau sửa.

Chỉ chuyển Done sau khi eval và review theo operating model. Remote CI và các gate của workstream khác giữ trạng thái riêng.

**Tiến độ 30/11/2026:** T001–T004 đã có diff và local eval pass; giữ trạng thái chờ review/remote CI, chưa đánh dấu Done.

**Tiến độ 01/12/2026:** T005 có harness và số đo trước/sau; local gate 5 giây, Maven 13/13 và Compose smoke pass. Vẫn chờ review/remote CI; timeout Hikari dùng chung và HTTP 500 của request học/review khi DB lỗi được ghi là giới hạn trong `evals.md`.

**CI/PR 01/12/2026:** PR #1 draft ở commit `a411991`; remote Temurin 21/PostgreSQL và Compose outage gates pass. Giữ T001–T005 chưa đánh dấu Done vì review còn mở và rủi ro Hikari dưới tải chưa được chốt.

**Quyết định 01/12/2026:** Chủ dự án chấp nhận timeout Hikari 2 giây cho local demo; [PR run 46603941685](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603941685) trên `879ad42` cũng success. Rủi ro pool cạn/P95 trước môi trường ngoài local vẫn mở. T001–T005 tiếp tục chờ review diff PR #1 theo operating model; chưa đánh dấu Done.

**CI sau review kỹ thuật:** [PR run 46608468011](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46608468011) trên `43e00d7` success cả ba job. T006 xác nhận một run `pull_request`, không có `push` trùng trên cùng SHA. T001–T006 chưa Done vì PR #1 chưa có review diff độc lập.

> Đối chiếu 14/12/2026: chưa task nào đủ eval + review để tick; trạng thái từng task và việc cần người xem [012 assessment](../012-status-audit/assessment.md).
