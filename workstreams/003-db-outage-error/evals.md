# Evals — DB outage error

| Gate | Kỳ vọng | Bằng chứng |
|---|---|---|
| Maven/PostgreSQL | Existing 13 tests và OpenAPI assertion mới pass | 01/12/2026: `mvn -B -q test` exit 0 trên embedded PostgreSQL thật, JDK 23.0.1; Surefire ArchitectureTest 4/4, DemoSlicePostgresTest 8/8, HealthControllerTest 1/1; tổng 13, failures/errors 0. Chạy lại sau khi giới hạn advice vào DemoController. |
| OpenAPI | Mọi demo operation mô tả 503 và JSON error DTO | 01/12/2026: test trong DemoSlicePostgresTest xác nhận POST review có 503 và schema ApiErrorResponse. HTTP `/v3/api-docs` trên Compose xác nhận cả 6 operation demo có 503. |
| Frontend | Test/build pass; client nhận error DTO | 01/12/2026: `npm.cmd test` exit 0, 8/8; `npm.cmd run build` exit 0. Error DTO có code/message/requestId; ApiProblem giữ requestId và retry logic hiện tại. |
| Compose DB outage | GET unit, GET reviews, POST review/session trả 503 và body chung; không ACK giả; phục hồi/retry đúng một lần | 01/12/2026: `docker compose -f infra/compose.yaml up --build -d` exit 0, build API bằng JDK 21; `pwsh -NoProfile -File workstreams/003-db-outage-error/check-db-outage-contract.ps1` exit 0 sau lần rebuild cuối. Khi DB dừng: GET unit 503/31 ms, GET reviews 503/2014 ms, POST review 503/2012 ms, POST session 503/2009 ms; code DEPENDENCY_UNAVAILABLE, body ba field và UUID hợp lệ. DB khởi động lại healthy, ready 200, review cùng eventId được accept một lần và retry giữ version/dueAt. `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0 sau phục hồi. |
| Diff/remote CI | Không whitespace lỗi; CI chỉ ghi khi có run thật | `git diff --check` exit 0, chỉ warning CRLF có trước ở `.gitignore`; file mới được quét trailing whitespace riêng, 0 match. Workflow compose-smoke đã gọi outage script, nhưng remote CI chưa có run. |

## Giới hạn

- Đã thử dừng container PostgreSQL local, chưa thử mất mạng từng phần, pool cạn dưới tải hoặc lỗi sau khi transaction commit nhưng trước ACK. Client phải retry cùng ID để phân giải trường hợp cuối.
- Hikari timeout 2 giây của workstream 002 áp dụng cho mọi DB request; chưa có load test. Workstream này không thay đổi timeout đó.
- Docker build thành công trên JDK 21 nhưng Maven tests local chạy JDK 23.0.1; remote CI JDK 21 vẫn cần run.
- ADR 0003 còn Proposed; code và contract là bản để review, chưa tự đánh dấu Done.
- Repo hiện có nhiều file modified/untracked từ trước; không gom tất cả thành commit/PR tự động.
