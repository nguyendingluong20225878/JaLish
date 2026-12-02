# Evals — 005 Content

| Gate | Phép kiểm cần chạy | Kết quả hiện tại |
|---|---|---|
| Data contract | ADR 0005, snapshot revision, provenance/license và quyền | ADR Proposed; API/DTO và source rights confirmation local đã code, policy production còn mở |
| PostgreSQL | FK/CHECK/unique, published immutability, version/race/rollback | V3/V4 constraints và publish race/rollback tests pass trên PostgreSQL 17.11 |
| Quyền | Editor/Publisher tách người; no role escalation/IDOR | Role từ JWT + DB; self-approve bị chặn; cấp role production còn mở |
| Public | Draft/in_review/approved/archived không lộ; Unicode/cursor | Search/detail chỉ current published; Unicode, cursor và archived filtering tests pass |
| UI | CMS/public mobile, keyboard, screenshot, screen reader | React CMS/public build; screenshot/screen reader chưa kiểm vì browser host không khả dụng |
| Học liệu | 20 cặp có nguồn/quyền và duyệt EN/JA độc lập | Chưa có cặp được duyệt; fixture `demo_*` không tính |
| CI | JDK 21, PostgreSQL và contract/client tests | Remote CI 3/3 pass với CMS/public PostgreSQL integration và web build; CMS HTTP smoke riêng còn mở |

Ngày 01/12/2026: repo chỉ có `demo_*` seed với hai cặp mẫu, không có CMS/auth/published revision; không dùng nó để tuyên bố E2 đạt. 005 phụ thuộc 004 cho actor/role. Câu hỏi về license/nguồn và người duyệt nằm trong ADR 0005.

## Migration đầu tiên — 01/12/2026

Thêm `V3__content_revision_foundation.sql`: source/lexeme/sense/pair/revision/example, FK/unique/role actor và trigger kiểm EN sense ↔ JA sense, luồng `draft → in_review → approved → published`, reviewer khác creator, source đã xác nhận quyền, có ví dụ, published snapshot/example/source bất biến và current revision phải thuộc đúng pair đã publish. `..\.tools\apache-maven-3.9.9\bin\mvn.cmd -B test` tại `backend` exit 0 trên PostgreSQL embedded 17.11 thật: 15/15; test mới cố tình gửi sai language, publish thẳng từ draft, tự duyệt, sửa example/source/revision sau duyệt và gán revision của pair khác, đều bị DB từ chối. Fixture EN/JA là nội dung tự soạn trong test, không phải học liệu được duyệt.

`docker compose -f infra/compose.yaml up --build -d` exit 0 với JDK 21; Flyway V1/V2/V3 `success=true` trên volume demo hiện có, `learning_pairs=0`, smoke demo cũ exit 0. Chưa có CMS/public API, auth role thật, Unicode search, UI hoặc 20 cặp được duyệt; T002 mới có schema/test, chưa đủ để đánh dấu Done hay gọi E2 đạt. Chưa có remote CI cho branch 004/005.

`docker compose -f infra/compose.yaml restart api` exit 0; `/health/ready` trở lại 200 sau restart, migration đã áp dụng được Flyway validate lại.

V3 đã áp dụng trên volume demo nên không sửa checksum. V4 `V4__content_approval_guard.sql` bổ sung chốt nội dung, quyền nguồn và ví dụ tại thời điểm `in_review → approved`. Local Maven `test` exit 0, 15/15 trên PostgreSQL embedded 17.11; Flyway áp dụng V1–V4. `docker compose -f infra/compose.yaml up --build -d` exit 0 với image Maven/JDK 21 sau khi tách dependency test vào Maven profile `tests` và đóng image bằng `-Pimage`; volume cũ báo V1–V4 `success=true`, `learning_pairs=0`, 32 demo learner còn nguyên. `http://localhost:5173/health/ready` 200; `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0. Chưa có CMS/public endpoint nên OpenAPI/client DTO chưa đổi; 005 mới có schema nội bộ, workstream spec và DB test.

Remote CI cho commit `48012f6` trên [PR nháp #2](https://github.com/nguyendingluong20225878/JaLish/pull/2), [run 46617588436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46617588436): `backend` JDK 21, `frontend`, `compose-smoke` đều `success` (workflow exit 0). CI xác nhận migrations và demo regression, chưa xác nhận CMS ownership, public filter, Unicode search, race/rollback hay review nội dung. `git diff --cached --check` exit 0; kiểm mẫu secret trên diff staged 0 hit; không stage `apps/web/dist/` hoặc `artifacts/`.

## Triển khai local — 02/12/2026

Thêm CMS create draft → review snapshot/provenance → submit → Publisher khác creator xác nhận quyền → approve → publish. API public chỉ trả current published pair; `JALISH_CONTENT_LOCAL_PUBLISH_ENABLED` mặc định false ngoài Compose/tests. Không cấp role hay publish học liệu thật. PostgreSQL integration tests kiểm self-approve, no draft leak, race/version, rollback khi update current revision lỗi và Unicode search. Cùng bộ test backend 21/21 exit 0 và Compose/JDK 21 exit 0; demo smoke exit 0, web `npm test` 8/8, build exit 0. OpenAPI springdoc có CMS/public paths; DTO React đã cập nhật.

Chưa có 20 cặp được biên tập hoặc người duyệt độc lập. ADR 0005 vẫn Proposed về license/role, API chưa có edit/revision kế tiếp/archive; archived filter được kiểm bằng fixture DB, chưa có archive workflow. Screenshot/keyboard/screen reader chưa chạy vì browser host không khả dụng. Không đánh dấu 005 Done hoặc mở publish production.

Remote [run 46836052749](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46836052749) cho commit `6e3d2bd`: backend JDK 21 và frontend success, Compose build failure trước smoke. CI chưa chứng minh CMS/public qua Compose. Bổ sung retry Maven image build và annotation lỗi cho lần chạy tiếp; vẫn cần remote CI xanh.

Remote [run 46836768707](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46836768707) cho commit `22ac5ae`: `backend` JDK 21, `frontend` và `compose-smoke` đều `success` 3/3. Backend integration tests kiểm CMS/public trên PostgreSQL thật; CI Compose chạy regression demo và auth Mailpit smoke, chưa có CMS HTTP smoke riêng hoặc review học liệu con người.
