# Evals — 004 Auth

| Gate | Phép kiểm cần chạy | Kết quả hiện tại |
|---|---|---|
| Contract | ADR 0004, OpenAPI và browser cookie/CSRF được chốt | ADR 0004 Accepted cho E1 browser; OpenAPI/API chưa code hoặc kiểm |
| PostgreSQL | Migration sạch/chạy lại, unique email, token hash/expiry, outbox rollback | V2 chạy sạch và trên volume cũ; constraint tests pass. Outbox rollback chưa chạy |
| Abuse | 401/403/IDOR, login/register rate limit, CSRF write, no role escalation | Chưa chạy |
| Refresh | Rotation atomic, reuse thu hồi family, logout/revocation | Chưa chạy |
| Frontend | Token chỉ ở memory/cookie, offline/error, keyboard/screen reader/mobile | Chưa chạy |
| CI/Compose | JDK 21, Mailpit local, smoke, secret scan | [PR #2](https://github.com/nguyendingluong20225878/JaLish/pull/2) CI JDK 21 pass 3/3 jobs; Mailpit/Auth smoke chưa chạy |

Ngày 01/12/2026: kiểm kê repo chưa có workstream 004; backend hiện chỉ là local demo không có Spring Security/worker/Mailpit. Không coi CI của 002/003 là bằng chứng cho Auth. Các quyết định mở ở ADR 0004 cần được xử lý trước phần code phụ thuộc.

Chủ dự án giao chọn phương án ADR 0004 ngày 01/12/2026. Đã chốt cookie refresh thay JSON, CSRF cho mọi write, JWT RS256 có `kid`, role/disabled check ở DB, token email mã hóa AES-256-GCM trong outbox và đăng ký 202 chung; cập nhật system/workstream spec tương ứng. Đây là quyết định contract, chưa phải bằng chứng implementation hay security review. Provider email, secret manager và quy trình cấp role production vẫn tách riêng. T001 chưa Done vì OpenAPI, phép kiểm contract và review bảo mật chưa có.

## Migration đầu tiên — 01/12/2026

Thêm `V2__identity_foundation.sql` với `app_users`, `user_roles`, `user_profiles`, `account_tokens`, `refresh_sessions`, `outbox_messages`. PostgreSQL có unique normalized email/token hash, FK user, role enum check, expiry và profile version/level/direction checks. Test fixture dùng email `example.invalid` và password hash giả, không có token/email thật. `..\.tools\apache-maven-3.9.9\bin\mvn.cmd -B test` tại `backend` exit 0 trên JDK 23.0.1 với PostgreSQL embedded 17.11 thật: 15/15 (10 DB integration, 4 ArchUnit, 1 health). Test mới xác nhận duplicate email, role ngoài danh sách, duplicate token hash và expiry không hợp lệ bị DB từ chối.

`docker compose -f infra/compose.yaml up --build -d` exit 0, API image build bằng Maven/JDK 21; trên volume demo hiện có, Flyway báo V1/V2/V3 `success=true`, `/health/ready` 200. `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0; 32 demo learners cũ còn trong DB, `app_users=0`. Chưa có Auth API, worker, Mailpit, JWT, CSRF hoặc rate limit; T002 mới có schema/test, chưa đủ để đánh dấu Done hay gọi E1 đạt. Chưa có remote CI cho branch 004/005.

`docker compose -f infra/compose.yaml restart api` exit 0; `/health/ready` trở lại 200 sau restart, Flyway xác nhận migration đã áp dụng mà không chạy lại lỗi.

Lần build lại sau thêm V4: `docker compose -f infra/compose.yaml up --build -d` exit 1 tại `mvn -B -q -DskipTests package` vì Maven vẫn tải test dependency `embedded-postgres-binaries-darwin-amd64` (62 MB) trong Docker Linux; Maven Central ngắt response khi mới nhận 41.7 MB. Thử `-Dmaven.test.skip=true` vẫn exit 1 vì Maven tiếp tục resolve test dependencies và Maven Central ngắt các binary cho Windows/macOS/Linux cùng ArchUnit. Đây là lỗi image packaging trước khi API khởi động, không phải lỗi migration. Tách test dependencies vào profile `tests` mặc định, profile `image` chỉ đóng ứng dụng; CI backend vẫn chạy `mvn test` đầy đủ.

Sau sửa: `..\.tools\apache-maven-3.9.9\bin\mvn.cmd --% -B -Pimage -Dmaven.test.skip=true package` tại `backend` exit 0; `..\.tools\apache-maven-3.9.9\bin\mvn.cmd -B test` exit 0, 15/15 trên JDK 23.0.1 với PostgreSQL embedded 17.11. `docker compose -f infra/compose.yaml up --build -d` exit 0, image Maven/JDK 21 build được; `flyway_schema_history` trên volume cũ báo V1–V4 đều `success=true`; `SELECT count(*) FROM demo_learners` = 32 và `app_users=0`. `http://localhost:5173/health/ready` trả 200 `{"status":"ready"}`; `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0. Lệnh kiểm tra 8080 trực tiếp từ host exit 1 vì API không public port, chỉ web proxy 5173 được expose; đây là lỗi URL kiểm tra, không phải lỗi API.

Chưa có endpoint Auth nên OpenAPI/client DTO chưa đổi; chỉ schema nội bộ và workstream spec/test được cập nhật. Không coi Compose demo smoke là Auth smoke hay bằng chứng outbox/JWT/CSRF hoạt động.

Remote CI cho commit `48012f6` trên [PR nháp #2](https://github.com/nguyendingluong20225878/JaLish/pull/2), [run 46617588436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46617588436): `backend` JDK 21, `frontend`, `compose-smoke` đều `success` (workflow exit 0). Đây là CI cho migrations và demo regression, chưa có Auth contract/security test hoặc review con người. Quét diff staged trước commit: `git diff --cached --check` exit 0; 6 mẫu private key, GitHub/AWS token, Bearer và secret assignment đều 0 hit. Chỉ stage 20 file của 004/005; `apps/web/dist/` và `artifacts/` untracked được giữ nguyên.
