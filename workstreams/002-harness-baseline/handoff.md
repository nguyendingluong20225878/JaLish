# Handoff — Harness baseline

Ngày cập nhật: 01/12/2026. Đọc [assessment](assessment.md), [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md) và [evals](evals.md) trước khi tiếp tục.

## Đã thay đổi

- API readiness dùng `ReadinessProbe` ở Application; `JdbcReadinessProbe` ở Infrastructure giữ truy vấn Flyway/PostgreSQL. HTTP contract giữ nguyên.
- Maven thêm ArchUnit JUnit 5 phiên bản 1.5.1 ở scope test. `ArchitectureTest` kiểm bốn chiều dependency đã ghi trong spec.
- Thêm test HTTP ready/live với PostgreSQL thật và test fallback 503 khi probe lỗi.
- Thêm harness readiness outage có đo API trực tiếp/web proxy, kiểm status/body/timeout và luôn khởi động lại DB; một script riêng kiểm tác động lên request học/review. Đặt Hikari connection timeout 2 giây để ready trả 503 trong gate 5 giây.
- Workflow chỉ chạy `push` trên `main`, giữ `pull_request` cho nhánh PR để tránh hai build Maven/Compose đồng thời trên cùng commit. ArchUnit chặn thêm Spring DAO/transaction import ở API và Spring/Jakarta/SQL ở Application.

## Bằng chứng

- Local `mvn -B -q test`: exit 0, 13 test pass (4 architecture, 8 PostgreSQL integration, 1 health fallback).
- `mvn -B -q -DskipTests package`: exit 0.
- `git diff --check`: exit 0; warning CRLF ở `.gitignore` đã có trước. File mới được quét trailing whitespace riêng.
- 01/12/2026: Compose chạy với PostgreSQL thật; khi dừng DB, live 200 và ready 503; sau khi khởi động lại, DB healthy và ready 200.
- 01/12/2026: trước sửa ready 503 sau 30.025/30.009 giây (API/proxy), harness exit 1; sau sửa 2.006/2.005 giây, exit 0. Ép curl timeout 1 giây cho exit 1 và vẫn phục hồi DB. Maven 13/13, Docker build và smoke học/review exit 0; impact check exit 0 sau khi đợi API ready để thử phục hồi.
- [PR #1 draft](https://github.com/nguyendingluong20225878/JaLish/pull/1) ở branch `codex/harness-db-outage-ci-review`, commit code `a411991`. [PR CI run 46603354253](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603354253) success: backend Temurin 21.0.13/Maven 13/13, frontend 8/8, Compose smoke và outage harness 002/003 pass.
- Chi tiết và giới hạn ở [evals](evals.md).
- 01/12/2026: sau sửa ranh giới của 003, Maven/PostgreSQL 13/13, Compose build JDK 21, readiness outage và smoke demo đều exit 0; số đo ready 503 khi DB dừng là 2011/2008 ms qua API/proxy. PR run `46605667949` attempt 2 success sau Maven Central HTTP 429 ở attempt 1; run trên workflow mới còn chờ.
- [PR run 46608468011](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46608468011) trên `43e00d7` success cả ba job; chỉ có một run `pull_request` trên SHA này.

## Còn mở

- PR còn Draft và chưa có review diff chấp thuận. Chủ dự án đã chấp nhận ADR 0003 và timeout Hikari 2 giây cho local demo ngày 01/12/2026; quyết định này không thay thế review PR.
- Local Maven dùng JDK 23.0.1, target 21; CI đã chạy Temurin 21.0.13 với PostgreSQL 17.12.
- Hikari timeout 2 giây áp dụng cho cả học/review. Workstream 003 đã sửa các request demo trả 503 `DEPENDENCY_UNAVAILABLE` khi DB dừng và kiểm retry cùng ID. Chưa đo pool contention hoặc P95 để biết ảnh hưởng dưới tải; trước môi trường ngoài local demo cần đánh giá và cấu hình timeout theo môi trường.
- Phép đo outage chỉ là local Compose, chưa kiểm mạng chập chờn hoặc migration lỗi.
- Workstreams 000/001 còn gate riêng: Foundation TODO, UI screen reader/offline/stale thật và 3–5 learner sessions. Remote CI của PR #1 đã xanh cho phạm vi đã chạy, không thay thế các eval thủ công này.
- HTTP 500 từng ghi nhận trong eval 002 là baseline trước sửa; contract 503 và eval sau sửa thuộc [workstream 003](../003-db-outage-error/intent.md).
- PR gồm change set nền 000/001 vì `main` chưa có backend/web/Compose; 142 ảnh/bản build vẫn untracked ở local, không bị xóa hoặc đưa vào PR.

## Bước tiếp theo nhỏ nhất

Người phụ trách review diff PR #1 trên phạm vi app baseline + workstreams 002/003. Sau review, cập nhật task status theo operating model và tiếp tục các gate riêng của workstream 001. Đo pool contention/P95 trước khi áp dụng timeout 2 giây ngoài local demo.
