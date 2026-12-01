# Evals — DB outage error

| Gate | Kỳ vọng | Bằng chứng |
|---|---|---|
| Maven/PostgreSQL | Existing 13 tests và OpenAPI assertion mới pass | 01/12/2026: `mvn -B -q test` exit 0 trên embedded PostgreSQL thật, JDK 23.0.1; Surefire ArchitectureTest 4/4, DemoSlicePostgresTest 8/8, HealthControllerTest 1/1; tổng 13, failures/errors 0. Chạy lại sau khi giới hạn advice vào DemoController. |
| OpenAPI | Mọi demo operation mô tả 503 và JSON error DTO | 01/12/2026: test trong DemoSlicePostgresTest xác nhận POST review có 503 và schema ApiErrorResponse. HTTP `/v3/api-docs` trên Compose xác nhận cả 6 operation demo có 503. |
| Frontend | Test/build pass; client nhận error DTO | 01/12/2026: `npm.cmd test` exit 0, 8/8; `npm.cmd run build` exit 0. Error DTO có code/message/requestId; ApiProblem giữ requestId và retry logic hiện tại. |
| Compose DB outage | GET unit, GET reviews, POST review/session trả 503 và body chung; không ACK giả; phục hồi/retry đúng một lần | 01/12/2026: `docker compose -f infra/compose.yaml up --build -d` exit 0, build API bằng JDK 21; `pwsh -NoProfile -File workstreams/003-db-outage-error/check-db-outage-contract.ps1` exit 0 sau lần rebuild cuối. Khi DB dừng: GET unit 503/31 ms, GET reviews 503/2014 ms, POST review 503/2012 ms, POST session 503/2009 ms; code DEPENDENCY_UNAVAILABLE, body ba field và UUID hợp lệ. DB khởi động lại healthy, ready 200, review cùng eventId được accept một lần và retry giữ version/dueAt. `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0 sau phục hồi. |
| Diff/remote CI | Không whitespace lỗi; JDK 21 và Compose outage trên remote | `git diff --cached --check` exit 0 trước commit; staged 86 file source/tài liệu, không có artifact/secret mẫu. [PR run 46603354253](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603354253) trên `a411991`: backend/frontend/compose-smoke đều success. Backend log xác nhận Temurin 21.0.13 và Maven 13/13; Compose log có `PASS DB outage contract check`; frontend 8/8. [Push run 46603213152](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603213152) cũng success. [PR #1 draft](https://github.com/nguyendingluong20225878/JaLish/pull/1) chờ review ADR 0003. |

## Giới hạn

- Đã thử dừng container PostgreSQL local, chưa thử mất mạng từng phần, pool cạn dưới tải hoặc lỗi sau khi transaction commit nhưng trước ACK. Client phải retry cùng ID để phân giải trường hợp cuối.
- Hikari timeout 2 giây của workstream 002 áp dụng cho mọi DB request; chưa có load test. Workstream này không thay đổi timeout đó.
- Docker build thành công trên JDK 21; Maven tests local chạy JDK 23.0.1 và remote CI đã chạy Temurin 21.0.13 trên PostgreSQL 17.12 thật.
- ADR 0003 đã được chủ dự án chấp nhận cho local demo ngày 01/12/2026; review diff PR #1 vẫn mở, chưa đánh dấu Done.
- Trước khi tạo branch, repo có nhiều thay đổi chưa commit; PR draft đã gom 86 file source/tài liệu cần thiết cho baseline + 002/003, không gom ảnh/bản build.

## Branch/PR và bằng chứng remote — 01/12/2026

`main` chưa có ứng dụng chạy được, nên [PR #1 draft](https://github.com/nguyendingluong20225878/JaLish/pull/1) mang change set nền 000/001 cùng 002/003 để CI có backend/web/Compose. Trước commit kiểm kê 14 tracked sửa + 214 untracked; 86 source/tài liệu được commit ở `a411991`, 142 screenshot/generated vẫn ở local và không vào PR. Quét mẫu private key/PAT/AWS key/credential URL: 0; không có staged file >1 MB. PR body nêu riêng ADR 0003 và rủi ro Hikari 2 giây.

[PR run 46603354253](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603354253) kết luận success: backend Temurin 21.0.13 chạy 13 test, failures/errors/skipped 0; frontend 8/8; Compose smoke chạy `./evals/smoke-demo.ps1`, harness 002 và `./workstreams/003-db-outage-error/check-db-outage-contract.ps1`, log xác nhận `PASS DB outage contract check`. Local sau khi nối workflow: script 003 exit 0, GET unit/reviews và POST review/session khi DB dừng trả 503 `DEPENDENCY_UNAVAILABLE` trong 2.223/2.012/2.018/2.008 giây; DB phục hồi, review retry cùng eventId giữ version/dueAt.

## Quyết định và CI tiếp theo — 01/12/2026

[PR run 46603941685](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603941685) trên commit `879ad42` kết luận success cho backend, frontend và compose-smoke. Chủ dự án đã chấp nhận [ADR 0003](../../docs/adr/0003-demo-db-outage-error.md), gồm code `DEPENDENCY_UNAVAILABLE` và phạm vi mapping cho local demo. PR #1 vẫn Draft, chưa có review diff chấp thuận; T001–T004 chưa Done.

## Rà soát kỹ thuật và CI — 01/12/2026

Rà soát sâu hơn tìm thấy `ApiErrors` ở API import trực tiếp `DataAccessResourceFailureException` và `CannotCreateTransactionException`, trái danh sách dependency được phép của workstream 002; ArchUnit hiện chưa chặn hai package này. T005 chuyển phân loại lỗi sang Infrastructure, giữ HTTP contract, và mở rộng gate kiến trúc. OpenAPI mô tả 503, client DTO nhận `code/message/requestId`; UI giữ cùng `eventId`/rating khi chưa có ACK. Outage harness kiểm bốn endpoint qua web, lỗi JSON không lộ SQL và retry cùng ID sau phục hồi. Mất mạng từng phần và lỗi sau commit/trước ACK vẫn là giới hạn của eval.

[Push run 46605660581](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46605660581) trên `e9b3e14` success cả ba job. [PR run 46605667949](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46605667949) lần 1 lỗi Docker Maven build do Maven Central HTTP 429; run attempt 2 success backend/frontend/compose-smoke. Review diff độc lập của PR #1 vẫn mở; chưa đánh dấu Done.

Sửa T005: `DependencyAwareDemoService` thuộc Infrastructure bọc delegate transactional, chuyển riêng lỗi resource DB/khởi tạo transaction thành `DemoDependencyUnavailable` thuộc Application; `ApiErrors` chỉ nhận lỗi Application để trả 503. Test rollback PostgreSQL được siết thêm: lỗi SQL do trigger không được phân loại thành dependency tạm thời. Lần `mvn -B -q test` đầu sau thêm assertion exit 1 ở testCompile vì bản JUnit hiện tại không có `assertNotInstanceOf`; đổi sang `assertFalse(instanceof ...)`, chạy lại exit 0. `mvn -B test` trước assertion cũng exit 0, tổng 13/13. Docker build JDK 21 exit 0. `pwsh -NoProfile -File workstreams/003-db-outage-error/check-db-outage-contract.ps1` exit 0: GET unit/reviews và POST review/session trả 503 `DEPENDENCY_UNAVAILABLE` lần lượt sau 2028/2009/2013/2008 ms khi DB dừng; DB phục hồi `healthy`, retry cùng eventId chỉ một tác động. `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0. Chờ CI trên commit mới; PR review độc lập vẫn mở.

[PR run 46608468011](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46608468011) trên commit code `43e00d7` kết luận success cho `backend`, `frontend`, `compose-smoke` (exit 0), gồm outage harness 003. T005 đã qua gate CI; task 003 vẫn chờ review diff độc lập theo operating model.
