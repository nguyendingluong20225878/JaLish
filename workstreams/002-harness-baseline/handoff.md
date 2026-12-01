# Handoff — Harness baseline

Ngày cập nhật: 01/12/2026. Đọc [assessment](assessment.md), [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md) và [evals](evals.md) trước khi tiếp tục.

## Đã thay đổi

- API readiness dùng `ReadinessProbe` ở Application; `JdbcReadinessProbe` ở Infrastructure giữ truy vấn Flyway/PostgreSQL. HTTP contract giữ nguyên.
- Maven thêm ArchUnit JUnit 5 phiên bản 1.5.1 ở scope test. `ArchitectureTest` kiểm bốn chiều dependency đã ghi trong spec.
- Thêm test HTTP ready/live với PostgreSQL thật và test fallback 503 khi probe lỗi.
- Thêm harness readiness outage có đo API trực tiếp/web proxy, kiểm status/body/timeout và luôn khởi động lại DB; một script riêng kiểm tác động lên request học/review. Đặt Hikari connection timeout 2 giây để ready trả 503 trong gate 5 giây.

## Bằng chứng

- Local `mvn -B -q test`: exit 0, 13 test pass (4 architecture, 8 PostgreSQL integration, 1 health fallback).
- `mvn -B -q -DskipTests package`: exit 0.
- `git diff --check`: exit 0; warning CRLF ở `.gitignore` đã có trước. File mới được quét trailing whitespace riêng.
- 01/12/2026: Compose chạy với PostgreSQL thật; khi dừng DB, live 200 và ready 503; sau khi khởi động lại, DB healthy và ready 200.
- 01/12/2026: trước sửa ready 503 sau 30.025/30.009 giây (API/proxy), harness exit 1; sau sửa 2.006/2.005 giây, exit 0. Ép curl timeout 1 giây cho exit 1 và vẫn phục hồi DB. Maven 13/13, Docker build và smoke học/review exit 0; impact check exit 0 sau khi đợi API ready để thử phục hồi.
- [PR #1 draft](https://github.com/nguyendingluong20225878/JaLish/pull/1) ở branch `codex/harness-db-outage-ci-review`, commit code `a411991`. [PR CI run 46603354253](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603354253) success: backend Temurin 21.0.13/Maven 13/13, frontend 8/8, Compose smoke và outage harness 002/003 pass.
- Chi tiết và giới hạn ở [evals](evals.md).

## Còn mở

- PR còn Draft và chưa có review chấp thuận; ADR 0003 vẫn Proposed. Không đánh dấu task Done chỉ vì CI xanh.
- Local Maven dùng JDK 23.0.1, target 21; CI đã chạy Temurin 21.0.13 với PostgreSQL 17.12.
- Hikari timeout 2 giây áp dụng cho cả học/review. Khi DB dừng, các request demo này hiện trả HTTP 500 (không có ACK giả) trong 49 ms–2.016 giây; spec §12 yêu cầu 503 cho DB timeout, cần contract/test riêng. Chưa đo pool contention hoặc P95 để biết ảnh hưởng dưới tải.
- Phép đo outage chỉ là local Compose, chưa kiểm mạng chập chờn hoặc migration lỗi.
- Workstreams 000/001 còn gate riêng: Foundation TODO, UI screen reader/offline/stale thật, 3–5 learner sessions và remote CI.
- HTTP 500 của demo khi DB dừng được xử lý như một API contract riêng trong [workstream 003](../003-db-outage-error/intent.md); 002 không tự nhận gate này là Done.
- PR gồm change set nền 000/001 vì `main` chưa có backend/web/Compose; 142 ảnh/bản build vẫn untracked ở local, không bị xóa hoặc đưa vào PR.

## Bước tiếp theo nhỏ nhất

Người phụ trách review PR #1, đặc biệt timeout Hikari dùng chung 2 giây và khả năng pool cạn dưới tải. Sau review, cập nhật ADR/task status và tiếp tục các gate riêng của workstream 001.
