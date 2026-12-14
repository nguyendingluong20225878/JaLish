# Evals — E3 Self-introduction

## POST attempt từ chối trường lạ — 07/12/2026

Chủ dự án chốt request có đúng sáu trường. `userId` và mọi trường dư, gồm giá trị `null`, trả `400 INVALID_ATTEMPT` trước khi ghi hoặc replay. Quy tắc nằm ở endpoint attempt. Chủ attempt lấy từ Auth principal. OpenAPI khai báo cả sáu trường bắt buộc và `additionalProperties: false`. DTO web đã dùng sáu trường nên giữ cùng shape.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git worktree add .tools/e3-post-strict codex/017-e3-attempt-progress` | 0 | Worktree riêng từ `80182969a10e38da3b7c52ef8f2e354c40438979`, khớp PR #14 trước sửa. Worktree content 019 không tham gia. |
| `mvn -o -B -q -Dmaven.repo.local=<cache cục bộ> test` trong `backend/` | 0 | 38/38 test, gồm 11 test attempt. Maven 3.9.9 và PostgreSQL nhúng 17.11 trong worktree riêng. Không dùng `JALISH_TEST_DB_URL` kế thừa. |
| `git diff --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 secret gate test và scan Git tracked. |

PostgreSQL kiểm `userId` và trường lạ khác không ghi attempt, answer hoặc progress ngay cả khi cùng ID đã commit. Request đúng sáu trường vẫn commit/replay. Full suite giữ coverage Auth/ownership, `baseVersion`, race, 410, rollback giữa các ghi và lỗi lúc COMMIT. OpenAPI test kiểm danh sách trường bắt buộc và `additionalProperties: false`. Reviewer độc lập vẫn cần review trước merge hoặc học thử.

## Kế hoạch trước code

- Prototype: bấm qua unit/activity/submit/result/review; states loading/empty/offline/stale/unconfirmed; không fetch backend hoặc lộ đáp án trước submit. Screenshot 320/768/1280 và 200% text/zoom khi công cụ cho phép; Tab/Enter/Space, focus, label/status.
- API tương lai: PG thật kiểm migration/constraint, Auth owner A/B, profile direction, draft/retired, unit ↔ pair revision, GET không đáp án, attempt ID replay/mismatch, baseVersion race và rollback giữa attempt/progress; OpenAPI ↔ client DTO. Test outcome/exit/SHA ghi khi có code, không nhận CI cũ.
- Content: provenance, license, người duyệt khác người tạo và quyền xuất bản trước khi dùng trong học chính thức.

## Bổ sung kế hoạch 05/12/2026 trước sửa prototype

- Kiểm rõ `activity → submitting → ACK` và `activity → submitting → no ACK → retry cùng attempt ID → submitting → ACK`; trước ACK không hiện đáp án/kết quả.
- Vào lượt mới từ State lab/result phải xóa attempt ID, đáp án cũ và lựa chọn cũ; trạng thái giả lập không tuyên bố đã đọc Auth, Content hoặc server.
- Rà lại ba câu hỏi trong ADR 0006 khớp spec và nêu hệ quả API/dữ liệu của mỗi lựa chọn. Tại thời điểm kế hoạch này ADR còn Proposed; quyết định 1A/2A/3A được ghi ở mục ngày 05/12/2026 bên dưới.

## Kết quả local 04/12/2026

| Lệnh/kiểm | Exit | Kết quả/giới hạn |
|---|---:|---|
| `npm test` tại `apps/web` | 0 | 4 test files, 13/13 tests; không phải test backend E3. |
| `npm run build` tại `apps/web` | 0 | TypeScript + Vite production build đạt; `e3-prototype.html` không được đưa vào `dist`. |
| `git diff --check` | 0 | Không có whitespace error. |
| `node evals/check-repo-secrets.mjs` | 0 | Credential gate đạt trên file Git tracked; không thay thế review bảo mật. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5 tests đạt. |
| Browser thật trên Vite dev `/e3-prototype.html` | đã xem | Đi Account → unit → activity → submit chưa xác nhận → retry ID → result → review; state loading/empty/offline/stale qua state lab. AX có heading, fieldset/legend, radio, alert/status. Chọn radio bằng Space, Tab tới Submit focus outline ~2.4px, Enter nộp. Trước submit DOM không có nhãn Answer/result; ví dụ Unit đã đổi tên khác câu hỏi. |
| Browser viewport 320/768/1280 CSS px | đã xem | Activity `scrollWidth` 305/753/1265 < viewport; ảnh `artifacts/e3-prototype/activity-{320,768,1280}.jpg`, `unconfirmed-320.jpg`, `result-768.jpg`. Ảnh trong `artifacts/` untracked, không đưa vào PR. |
| Zoom/text scale 200%, screen reader thực, usability 3–5 người | chưa kiểm | Browser automation không điều khiển zoom đáng tin; AX snapshot không thay thế screen reader. Cần người review thực hiện. |

Đây là prototype offline với ACK mô phỏng; không chứng minh API, Auth, PostgreSQL, quyền hay học liệu được duyệt. Không đánh dấu test của demo là bằng chứng learner/Auth thật. [PR #11 draft](https://github.com/nguyendingluong20225878/JaLish/pull/11) xếp trên PR #10. CI của head mới phải được kiểm sau commit tài liệu này; không lấy CI của base PR thay thế.

## Rà lại working tree 05/12/2026

Ban đầu branch `codex/014-e3-self-introduction-plan` ở `b0bac66`; `git status --short` chỉ có `?? apps/web/dist/` và `?? artifacts/`, một worktree, không có diff tracked. Giữ hai thư mục untracked ngoài commit. Phát hiện prototype bỏ qua `submitting`, State lab có thể tái dùng lựa chọn/attempt ID cũ, và copy giả lập dễ bị hiểu là Auth/content thật; spec liệt kê ba câu hỏi ADR không khớp ADR. Đã sửa prototype, state inventory và bảng quyết định trước khi kết luận eval.

| Lệnh/kiểm trên working tree mới | Exit | Kết quả/giới hạn |
|---|---:|---|
| `npm test` tại `apps/web` | 0 | 4 files, 13/13 tests; không xác nhận E3 backend. |
| `npm run build` tại `apps/web` | 0 | TypeScript + Vite build đạt. `Test-Path apps/web/dist/e3-prototype.html` trả `False`: prototype dev-only không nằm trong HTML production. |
| `git diff --check` | 0 | Không có whitespace error. |
| `npm run dev -- --host 127.0.0.1` | 1 sau dừng | npm chuyển tham số sai cho Vite; dừng tiến trình rồi chạy `npm run dev` đúng, Vite sẵn sàng tại 5173. |
| Browser thật `/e3-prototype.html` | đã xem | Account preview → unit → activity. Chọn đáp án, vào offline rồi reconnect vẫn giữ radio đã chọn. Enter trên Submit vào `submitting`, DOM chưa có `Answer:`; State lab disabled, attempt ID tạo một lần. No ACK → unconfirmed → retry giữ nguyên ID, vẫn không có đáp án; ACK mới hiển thị kết quả. Mở lượt mới từ State lab: radio trống, Submit disabled, ID mới khác ID cũ. AX có heading, radio, `status`/`alert`; Space/Enter hoạt động. Không có request Auth/Content/demo. |
| Browser viewport 320/768/1280 CSS px | đã xem | `scrollWidth` không vượt `innerWidth`: 305/320, 768/768, 1280/1280. Ảnh mới ở `artifacts/e3-prototype/{activity-320,activity-1280,submitting-320,result-768,error-320}-2026-12-05.jpg`; ảnh local untracked, không đưa vào PR. |
| `docker info --format '{{.ServerVersion}}'` | 1 | Docker Desktop Linux Engine pipe không có. Không chạy Auth/PostgreSQL E2E local; CI của commit trước không chứng minh working tree mới. |

Chưa kiểm zoom/text scale 200%, screen reader thật, 3–5 người học và review độc lập. Attempt ID prototype chỉ ở bộ nhớ; browser reload/close có thể mất ID, nên không dùng nó làm bằng chứng retry bền qua phiên. Header đã bỏ link sang Account thật để tránh lối thoát vô ý trong submitting/unconfirmed. Chưa có học liệu được duyệt; không coi câu ví dụ prototype là published.

CI của code commit `23c400e7b0657fcabd104a1a344cc7f066dba3c1`: [run 47474591433](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47474591433) `completed/success` 4/4 (`frontend`, `backend`, `compose-smoke`, `credential-gate`), đọc GitHub Checks API ngày 05/12/2026. Run này kiểm commit có prototype/ADR đã sửa; commit tài liệu ghi bằng chứng đến sau phải kiểm riêng trên head mới. Compose smoke trên CI không chứng minh Auth/learning E3 thật vì PR này không có API/schema E3.

## Kế hoạch rà quyết định 1A/2A/3A — 05/12/2026

- Kiểm ADR 0006, spec, plan, tasks, checklist và README nhất quán: quyết định **đã chốt bởi chủ dự án**, nhưng quyền học liệu/người duyệt và Auth/kiến trúc review **chưa có bằng chứng**.
- Thay đổi chỉ là tài liệu: `git diff --check`, kiểm link tài liệu nội bộ và credential gate; không dùng web build/backend test cũ để kết luận tài liệu mới.
- Gate trước code: Content owner ghi hồ sơ học liệu tự soạn/asset ngoài, tính đúng EN/JA và Publisher khác tác giả; Auth/kiến trúc reviewer chấp thuận contract/test plan. Gate sau code: PostgreSQL thật cho ownership, idempotency, `baseVersion`, race, 410 và rollback. [Checklist](review-checklist.md) chưa được ký.

## Kết quả rà tài liệu 05/12/2026

Trước khi sửa, HEAD `26f9b30c23c352d42eb2ef303594667c1efb9bbb` trên branch `codex/014-e3-self-introduction-plan`, một worktree và không có tracked diff. `git status --short` chỉ có `?? apps/web/dist/` và `?? artifacts/`; giữ nguyên, không đưa vào commit. PR #11 vẫn là draft.

| Lệnh/kiểm trên working tree tài liệu | Exit | Kết quả/giới hạn |
|---|---:|---|
| `git diff --check` | 0 | Không có whitespace error trong tracked diff. |
| `git diff --cached --check` sau khi stage 9 file tài liệu cụ thể | 0 | Staged diff không có whitespace error; `apps/web/dist/` và `artifacts/` không được stage. |
| Kiểm 35 liên kết Markdown tương đối trong 9 file README/ADR/workstream 011 đã sửa bằng PowerShell `Test-Path -LiteralPath` | 0 | 35/35 đường dẫn tồn tại; không kiểm anchor hay URL ngoài. |
| `node evals/check-repo-secrets.mjs` sau khi stage | 0 | Credential gate đạt trên file Git tracked, gồm checklist mới; không thay thế security review. |
| Đối chiếu ADR 0006, spec, plan, tasks, README, checklist | đã rà | 1A/2A/3A đã chốt bởi chủ dự án; reviewer Content/Auth và bằng chứng quyền chưa có. Không có migration/API/schema/activity E3 trong thay đổi này. |

CI của SHA mới phải kiểm sau khi push; không lấy run `47474855634` của HEAD trước làm bằng chứng cho diff này. Không chạy web/backend test cho thay đổi chỉ có Markdown: kết quả 13/13 web test và CI trước đó không phải eval của tài liệu mới, cũng không xác nhận PostgreSQL E3.

## Gate điều chỉnh — 05/12/2026, trước PR Content CMS

Chủ dự án xác nhận làm Content owner và triển khai kỹ thuật cho N5 đầu; ADR 0006 cho code API/schema trong PR draft với fixture chỉ ở test và PostgreSQL thật. Đây **không** là review Publisher hay Auth/kiến trúc độc lập. Trước merge hoặc mời learner học thử, hai review trong [checklist](review-checklist.md) phải có người, ngày, SHA và bằng chứng; thiếu thì giữ draft, không publish học liệu thật.

- PR Content CMS: kiểm migration additive/restart, Editor tạo draft, author không tự approve, Publisher độc lập, metadata quyền từng thành phần, pair revision published, revision bất biến, draft không hiện learner. Dùng PostgreSQL thật, OpenAPI ↔ client DTO, secret scan. Fixture tạo và dọn trong test; không seed demo hay catalog thật.
- Ba repo trong [reference audit](../../docs/research/reference-repos-audit.md) chỉ gợi ý luồng/cấu trúc; không nhập học liệu/asset. Nội dung JA←EN tự biên soạn phải ghi tác giả, nguồn tham khảo và quyền từng thành phần, rồi chờ Publisher khác tác giả duyệt trước học thử.
- Lộ trình: hoàn thiện N5 và gate nội dung, sau đó N4 → N3 → N2. Mỗi level có biên soạn/review riêng dù dùng chung code.
- Baseline PR #11 trước lượt này: `24d20b80cd6b43d853eed2a49df604bfc21b5ea0`, [CI 47476503508](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47476503508) 4/4; không dùng CI này thay cho PR triển khai mới.

### Kiểm tài liệu gate mới trên working tree

| Lệnh/kiểm | Exit | Kết quả/giới hạn |
|---|---:|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log -5 --oneline` | 0 | Trước sửa: branch PR #11 ở `24d20b8`, một worktree; chỉ `apps/web/dist/`, `artifacts/` untracked. Giữ nguyên. |
| `git diff --check` | 0 | Không có whitespace error trong diff tài liệu. |
| PowerShell `Test-Path -LiteralPath` cho liên kết tương đối trong 10 file thay đổi | 0 | 41/41 đường dẫn tồn tại; chưa kiểm anchors/URL ngoài. |

Các dòng lịch sử ở trên phản ánh gate cũ tại thời điểm ghi. Gate mới có hiệu lực theo ADR 0006; chưa có reviewer độc lập hoặc nội dung published.

## PR draft Content CMS — bằng chứng local 05/12/2026

Branch `codex/015-e3-content-cms` từ PR #11 head `28244e9ed016b5439d231596413b8ab5d06f4525`. Test fixture tạo trong PostgreSQL nhúng của test; code/migration **không seed** unit hoặc asset vào DB thật. Không đăng ký learner GET/attempt/progress; query `published()` nội bộ chỉ dùng để kiểm pointer/draft isolation. `JALISH_LEARNING_LOCAL_PUBLISH_ENABLED` mặc định false; chỉ test đặt true.

| Lệnh/kiểm | Exit | Kết quả/giới hạn |
|---|---:|---|
| `mvn -B '-Dtest=LearningContentPostgresTest,FoundationMigrationTest' test` (lần đầu) | 1 | Migration V7/restart đạt; test mới thất bại vì assertion tìm chuỗi `explanation` trong JSON bắt cả khóa attribution `componentKey=explanation`. Sửa assertion kiểm trường `explanationEn`, không đổi hành vi API. |
| Cùng lệnh với Maven 3.9.9 ngoài repo sau sửa assertion | 0 | 3/3 tests, PostgreSQL nhúng 17.11: migration fresh/restart, Content CMS draft/review/publish, self-approval guard, provenance, published pair, rollback, publish race, OpenAPI paths. |
| `mvn -B test` trước lượt siết guard cuối | 0 | 26/26 tests backend, gồm ArchUnit và Auth/Content cũ. Thay đổi sau đó ở guard migration và bỏ learner GET chỉ được xác nhận bằng targeted run kế tiếp và CI SHA mới; không coi run này là full test của diff cuối. |
| `npm test` tại `apps/web` | 0 | 13/13 tests; không phải UI E3 tích hợp. |
| `npx tsc --noEmit -p tsconfig.json` tại `apps/web` | 0 | Client DTO typecheck; không ghi đè `apps/web/dist/`. |
| `docker info --format '{{.ServerVersion}}'` | 1 | Docker daemon local không có. Maven 3.9.9 cài ngoài repo; local Java 23 biên dịch `release 21`, PostgreSQL nhúng 17.11. CI cần kiểm stack của runner trên SHA mới. |

Reviewer Content/Publisher và reviewer kỹ thuật độc lập vẫn chưa xác nhận; các test chỉ kiểm ràng buộc kỹ thuật, không chấm đúng nghĩa hay quyền thực tế. Cần ghi CI đúng SHA sau push; không lấy CI PR #11 thay thế.

### Kiểm sau khi siết guard và giới hạn PR CMS

| Lệnh/kiểm trên diff cuối trước commit | Exit | Kết quả/giới hạn |
|---|---:|---|
| `mvn -B '-Dtest=LearningContentPostgresTest,FoundationMigrationTest' test` với Maven 3.9.9 ngoài repo | 0 | 3/3 tests; V7 fresh/restart, guard provenance/pair, no-self-approval, rollback, publish race và OpenAPI request schema. PostgreSQL nhúng 17.11. |
| `npx tsc --noEmit -p tsconfig.json` tại `apps/web` | 0 | DTO CMS hợp lệ; không ghi đè dist untracked. |
| `git diff --cached --check` | 0 | Không có whitespace error trong 15 file staged. |
| `node evals/check-repo-secrets.mjs` sau stage | 0 | Quét file Git tracked gồm migration/test/DTO mới; không phải review bảo mật. |
| PowerShell `Test-Path -LiteralPath` cho liên kết tương đối trong 6 tài liệu PR code | 0 | 38/38 đường dẫn tồn tại; không kiểm anchors/URL ngoài. |

Không chạy `npm run build` local vì sẽ ghi đè `apps/web/dist/` chưa theo dõi; CI frontend của SHA mới phải xác nhận build. `npm test` 13/13 ở lần trước không chạy lại sau khi chỉ bỏ helper learner GET chưa dùng; TypeScript check đã chạy sau thay đổi đó. Full backend 26/26 là trước guard cuối; CI của SHA mới cần chạy lại toàn bộ.

Sau khi mở [PR #12 draft](https://github.com/nguyendingluong20225878/JaLish/pull/12), bổ sung các negative case: nguồn `external` bị chặn, draft không thể đặt làm current revision, CMS review không Auth trả 401, publish flag mặc định false bị chặn. Chạy lại `mvn -B '-Dtest=LearningContentPostgresTest,FoundationMigrationTest' test` với PostgreSQL nhúng 17.11: **exit 0, 3/3 tests**, không có failure/error. Hai review độc lập vẫn mở; test fixture published chỉ tồn tại trong DB tạm của test.

## Kế hoạch PR learner GET riêng — 06/12/2026, trước code

Baseline là PR #12 `1c871a58324be53ff4a84e112b6bc57ba1651a5a`; CI trước đó không xác nhận branch mới. Kiểm V8 fresh/restart và backfill, published đúng `unitRevisionId/activityId/activityRevisionId/pairRevisionId`; draft, chưa có unit, pair/unit archived, local publish flag false đều 404. Dùng JWT thật trên MockMvc và PostgreSQL thật để kiểm 401 thiếu/sai Auth hoặc account chưa xác minh, 403 profile chưa lưu/sai hướng/thiếu role; level nullable không bị chặn. Trả 503 khi dependency data access lỗi. So JSON **và schema OpenAPI reachable từ GET** để loại đáp án, rubric, explanation, provenance nội bộ. Xác nhận không có bảng progress/attempt mới, không có SQL/demo fixture trong code GET. Test `Cache-Control: no-store` và response progress `not_started/0/persisted:false`. Full backend tests sau thay đổi cuối; web test/typecheck và secret gate. Ghi lệnh, exit, SHA, CI mới sau chạy.


## PR draft learner GET — bằng chứng working tree 06/12/2026

Branch `codex/016-e3-learner-get` từ PR #12 head `1c871a5`; đầu phiên chỉ `apps/web/dist/`, `artifacts/` untracked, không stage hoặc sửa hai thư mục. V8 chỉ thêm logical `learning_activities` và `activity_id`, backfill activity draft V7 mà không đổi revision ID; trigger chấp nhận INSERT cũ của PR #12 để rollback/rolling deploy còn tạo draft. Không có migration attempt/progress, seed học liệu hoặc route POST. `jalish.learning.local-publish-enabled` vẫn mặc định false. Test chỉ publish fixture trong PostgreSQL tạm.

| Lệnh/kiểm trên working tree GET | Exit | Kết quả/giới hạn |
|---|---:|---|
| `mvn -q '-Dtest=LearningContentPostgresTest,FoundationMigrationTest' test` lần đầu | 1 | Test phát hiện OpenAPI 200 thiếu schema; đã gắn schema response rõ ràng. Lần thứ hai còn thiếu media type `application/json`; đã sửa. Không dùng hai lần lỗi làm bằng chứng đạt. |
| `mvn -q '-Dtest=LearningContentPostgresTest' test` sau sửa schema/media type | 0 | 1/1 test với PostgreSQL 17.11 và JWT thật: 401 thiếu/sai token, 403 role/profile/direction, 404 draft/thiếu publish/local flag, 200 đúng revision và không lộ đáp án/provenance nội bộ qua JSON hoặc reachable OpenAPI schema, 503 lỗi DB, no-store, không ghi demo/progress. Các case unit/pair archived được thêm sau targeted run và được kiểm trong full suite bên dưới. |
| `mvn -q test` trước bổ sung trigger rollback, Maven 3.9.9 ngoài repo | 0 | 27/27 tests, 0 failure/error trong 6 surefire suites. PostgreSQL nhúng 17.11: V1–V8 fresh/restart, nâng cấp V7 có activity draft giữ revision ID, Auth/Content/learner GET và ArchUnit. Trigger mới cần full suite sau sửa; không lấy run này thay thế. |
| `mvn -q test` sau bổ sung trigger rollback và test cuối | 0 | 27/27 tests, 0 failure/error trong 6 surefire suites. Test V7→V8 kiểm backfill draft cũ và INSERT kiểu PR #12 sau nâng cấp tự cấp logical ID; các test GET/Auth/Content/ArchUnit vẫn đạt. |
| `npm test` tại `apps/web` | 0 | 4 files, 13/13 tests; chưa có UI học kết nối API. |
| `npx tsc --noEmit -p tsconfig.json` tại `apps/web` | 0 | DTO learner GET typecheck; không ghi đè `apps/web/dist/`. |
| `git diff --check` | 0 | Không có whitespace error ở tracked diff; Git chỉ báo chuyển LF/CRLF khi thao tác trên Windows. |
| `git diff --cached --check` sau stage 21 file cụ thể | 0 | Không có whitespace error; hai thư mục untracked không được stage. |
| `node evals/check-repo-secrets.mjs` sau stage | 0 | Credential gate đạt trên file Git tracked gồm V8/test/DTO; đây không phải security review toàn diện. |

[PR #13 draft](https://github.com/nguyendingluong20225878/JaLish/pull/13) xếp trên #12; code commit trung gian `f7c3cd0786b070d06437954b47ebfce0ba05443b` có [CI run 47548353574](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47548353574). Sau bổ sung trigger phải kiểm CI của head cuối riêng, không lấy run cũ thay thế. Không chạy build web local vì `apps/web/dist/` untracked phải giữ nguyên; CI frontend sẽ chạy build. Không có browser E2E Auth/learning trong PR này vì chưa có UI kết nối và local catalog mặc định khóa. Reviewer Content/Publisher và Auth/kiến trúc vẫn mở; PR này chưa có học liệu thật được duyệt hoặc published cho learner.


## PR draft POST attempt/progress — kế hoạch và bằng chứng working tree 06/12/2026

Đầu phiên: `codex/016-e3-learner-get` ở `8a83279ea31d0ef11e67481ae5e9e6533712cef9` (khớp head PR #13 được bàn giao), một worktree, chỉ `apps/web/dist/` và `artifacts/` untracked; giữ nguyên, không stage. Branch mới `codex/017-e3-attempt-progress` tạo từ đúng SHA đó. Máy không có `gh` CLI; sau khi push đã đọc GitHub REST API công khai (không xác thực): PR #13 open, draft, head `8a83279`, check runs của SHA đó 4/4 `success` (`credential-gate`, `backend`, `frontend`, `compose-smoke`). Chưa có PR cho branch mới, nên chưa có CI của nó.

**Kế hoạch eval trước code:** PostgreSQL thật cho Auth 401/403 và profile/direction, ownership A/B (kể cả `userId` giả trong body), replay cùng ID/payload, mất ACK rồi retry, mismatch ID/payload, stale `baseVersion`, race hai attempt mới cùng version với khóa thật, retry cùng ID chạy song song, 410 không ghi, replay sau thu hồi, rollback khi lỗi giữa ghi attempt/answer và progress, GET progress đúng learner, migration fresh/restart/upgrade V7→V9, OpenAPI request/response, log không chứa option/email/token. Không dùng mock DB cho transaction/race.

Môi trường: Windows 11, Java 23.0.1 biên dịch `release 21`, Maven 3.9.9 ngoài repo, PostgreSQL nhúng 17.11 (zonky) cho test, Node 22 cho web. Test class mới dùng DB riêng: với `JALISH_TEST_DB_URL` (CI) tạo database tạm trên cùng server PostgreSQL 17.12 vì CI dùng chung DB giữa các class và slug unit là duy nhất.

| Lệnh/kiểm trên working tree POST | Exit | Kết quả/giới hạn |
|---|---:|---|
| `mvn -B -q '-Dtest=LearningAttemptPostgresTest,LearningContentPostgresTest,FoundationMigrationTest,ArchitectureTest' test` lần đầu | 1 | 15/16 đạt. Case gửi `userId` trong body mong 400 nhưng nhận 200 vì Jackson của app bỏ qua trường lạ toàn cục. Đổi contract thành "trường lạ bị bỏ qua, principal vẫn là chủ" và chuyển kiểm sang test ownership; không dùng lần này làm bằng chứng đạt. |
| `mvn -B -q test` sau sửa | 0 | **35/35**, 0 failure/error trong 7 suite: `LearningAttemptPostgresTest` 8/8, `LearningContentPostgresTest` 1/1, `FoundationMigrationTest` 3/3 (V1–V9 fresh/restart, V5→V9, V7→V9 có draft), `DemoSlicePostgresTest` 17/17, `ArchitectureTest` 4/4, Health 1/1, mail log 1/1. |
| Mutation: bỏ `FOR UPDATE` trên progress rồi chạy hai test race | 1 (mong đợi) | 2/2 fail: hai attempt mới cùng version ra `[200,503]` thay vì `[200,409]`; retry cùng ID song song ra 503 thay vì replay 200. Unique `(user_id,unit_id,result_version)` vẫn chặn commit đôi. Đã khôi phục code, kiểm còn đúng 1 `FOR UPDATE`. |
| `npm test` tại `apps/web` | 0 | 4 files, 13/13; chưa có UI kết nối POST. |
| `npx tsc --noEmit -p tsconfig.json` tại `apps/web` | 0 | DTO GET/POST mới typecheck. |
| `npx vite build --outDir <scratchpad>/web-dist --emptyOutDir` | 0 | Build production ra thư mục tạm ngoài repo, không ghi đè `apps/web/dist/` untracked. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5. |
| `node evals/check-repo-secrets.mjs` sau stage 16 file | 0 | Credential gate đạt trên file tracked/staged; không phải security review toàn diện. |
| `node evals/check-compose-required-env.mjs` | 0 | Compose bắt buộc `JALISH_OUTBOX_KEY`, không khởi container. |
| `git diff --check`, `git diff --cached --check` | 0 | Không có whitespace error. |
| `docker info` / `docker compose ps` | 0 | Docker 29.8.0 có mặt; stack demo local của người dùng đang chạy với volume riêng. **Không chạy** `check-migration-restart.ps1`/smoke trên stack này vì sẽ build lại API, áp V9 vào volume và restart dịch vụ người dùng đang dùng. CI `compose-smoke` của PR mới phải chạy gate restart. |

Phạm vi được kiểm trong `LearningAttemptPostgresTest` (PostgreSQL thật, JWT thật qua MockMvc, CSRF cookie/header): 401 thiếu/sai token/email chưa xác minh, 403 thiếu CSRF/role/profile/direction; 400 attemptId không phải v4, baseVersion âm, thiếu trường, JSON hỏng, path không phải UUID, option lạ; 404 activity/revision/pair không khớp; publish flag tắt 404; các case lỗi không ghi attempt/progress. Mất ACK: retry trả JSON y hệt, 1 attempt, version 1; khác option hoặc baseVersion cùng ID 409; stale 0/7 409 không ghi; replay sau khi progress lên 2 vẫn trả version 1. Ownership: B gửi `userId` của A vẫn ghi cho B; B dùng attemptId của A nhận 409 stale/kết quả của chính B, không nhận replay của A; GET mỗi người thấy version riêng. Race: khóa hàng progress bằng kết nối ngoài, chờ `pg_stat_activity` thấy 2 request chờ Lock rồi nhả: một 200, một 409; race version 0 không khóa ngoài: một 200, một 409; retry cùng ID song song: hai 200 cùng body, 1 commit. Thu hồi: archive unit/pair → 410, không ghi, learner mới không có cả hàng progress; replay attempt cũ vẫn 200, khác payload 409. Rollback: trigger lỗi khi UPDATE progress → 503, 0 attempt/answer/progress, GET `persisted:false`; retry cùng ID sau đó commit version 1. DB: UPDATE/DELETE attempt/answer bị chặn, chèn attempt trùng `result_version` bị unique chặn; `demo_*` không đổi. OpenAPI có 200/400/401/403/404/409/410/503, request đúng sáu trường không có `userId`. Log bắt trong test không chứa option ID, email hay access token.

**Giới hạn:** chưa có CI cho SHA mới (CI chỉ chạy trên `pull_request`, cần mở PR draft). Chưa test case revision bị thay bằng revision published mới (cần dựng revision 2 qua CMS; code xử lý 410 theo `current_revision_id`), chưa test commit lỗi sau khi service trả về (chỉ suy từ code: lỗi commit thành 503). Không có Auth/browser E2E hoặc UI học kết nối API; Compose smoke local không chạy như trên. Fixture published chỉ trong DB test tạm, không phải học liệu được Publisher duyệt. Reviewer Publisher và kỹ thuật độc lập (T002/T003) vẫn mở.


## Rà điểm contract còn mở của PR POST — 06/12/2026 (lượt 2)

Đầu lượt: branch `codex/017-e3-attempt-progress` ở `4333cb1dc03378c7e8f5b6813e1225d35ec41456`, trùng `origin`; một worktree; chỉ `apps/web/dist/` và `artifacts/` untracked (giữ nguyên). GitHub REST API công khai trả **0 PR** cho branch này nên vẫn chưa có CI. Môi trường không có `gh` hay công cụ GitHub nào được phép dùng, nên PR draft phải được mở thủ công (xem handoff).

| Lệnh/kiểm trên working tree (cha `4333cb1`) | Exit | Kết quả/giới hạn |
|---|---:|---|
| `mvn -B -q '-Dtest=LearningAttemptPostgresTest' test` | 0 | 10/10, thêm `supersededRevisionRejectsNewAttemptsButReplaysCommittedOnes` và `commitFailureReturns503AndLeavesNoAttempt`; test mất ACK thêm kiểm GET sau 409 trả version đã commit. |
| Mutation: thu hẹp `catch` về chỉ `DataAccessException` | 1 (mong đợi) | Test lỗi commit fail: lỗi lúc COMMIT không còn thành 503. |
| Mutation: bỏ điều kiện `!snapshot.current()` | 1 (mong đợi) | Test superseded fail: attempt mới trên revision 1 không còn 410. Đã khôi phục; `git diff --quiet -- backend/src/main` exit 0. |
| `mvn -B -q test` sau diff code/test cuối | 0 | **37/37** trong 7 suite (surefire): Attempt 10, Content 1, Migration 3, Demo 17, Architecture 4, Health 1, mail log 1. |
| `npm test` tại `apps/web` | 0 | 13/13. Diff web chỉ là comment trong DTO. |
| `npx tsc --noEmit -p tsconfig.json` tại `apps/web` | 0 | DTO typecheck. |

Kết quả rà:
- **Superseded/archived/ID không khớp:** đã tách thành bảng trong `spec.md`. Revision 2 được dựng bằng SQL trong DB test, đi qua guard V7/V8; với revision 1, 410 không ghi và replay trả nguyên snapshot cũ. Revision 1 trộn activity revision 2 cho ra 404. Option cũ trên revision 2 cho ra 400. GET trả revision 2 cùng `activityId` logical và giữ progress v1; attempt trên revision 2 cho ra v2. Test khôi phục `current_revision_id` sau khi chạy.
- **Lỗi đúng lúc COMMIT:** constraint trigger `DEFERRABLE INITIALLY DEFERRED` chỉ raise khi COMMIT. Service ném `LearningDependencyUnavailable` với cause là `TransactionException` (chứng minh lỗi đến từ COMMIT), HTTP 503, 0 attempt/answer/progress; retry cùng ID commit v1. Không phát hiện lỗi code nào cần sửa.
- **`userId` lạ:** giữ hành vi bỏ qua, ghi lựa chọn A/B và đề xuất B; chờ chủ dự án, không đổi API.
- **Phục hồi 409:** xác nhận GET là đường lấy version mới; ghi quy tắc client trong spec và DTO.
- **Lưu giữ:** V9 chưa có đường xóa (FK không cascade + trigger bất biến). Đã viết [ADR 0007 Proposed](../../docs/adr/0007-learning-history-retention.md); chưa chọn thời hạn, chưa xóa dữ liệu.

Giới hạn: vẫn chưa có CI cho head mới; chưa có Compose smoke/migration restart local (stack demo của người dùng đang chạy); không có Auth/browser E2E hay UI. Revision 2 dựng bằng SQL, chưa qua API CMS vì API đó chưa có.


## PR draft UI học `/learn` — bằng chứng working tree 06/12/2026

Đầu lượt: `codex/017-e3-attempt-progress` ở `80182969a10e38da3b7c52ef8f2e354c40438979`, trùng `origin`; một worktree; chỉ `apps/web/dist/` và `artifacts/` untracked. GitHub API công khai: **0 PR và 0 check run** cho SHA này. **Gate mở:** nhánh POST chưa có PR draft hay CI, nên PR UI này không kết luận tích hợp đã đạt. Branch UI `codex/018-e3-learning-ui` tạo từ đúng SHA đó. Diff không đụng `backend/`.

**Hai loại bằng chứng, không gộp:**
- (1) *Fixture*: test component vitest/jsdom với response giả, và kiểm Chrome headless qua CDP trên trang dev `learn-fixture.html` (response giả, banner "UI fixture"). Không phải Auth end-to-end.
- (2) *API/PostgreSQL thật*: test contract backend có sẵn của GET/POST.

| Lệnh/kiểm | Exit | Kết quả/giới hạn |
|---|---:|---|
| `npm test` tại `apps/web` (lần đầu sau khi thêm test) | 1 | 25/27: hai assertion `radio.disabled` sai vì input trong `<fieldset disabled>` không tự có thuộc tính `disabled`. Đã thêm `disabled` cho từng radio. |
| `npm test` / `npx vitest run` (nhiều lần ngay sau đó) | 1 | Mọi suite, kể cả suite không đụng tới, báo "Vitest failed to find the current suite/runner" lúc load. Không có tiến trình vitest nào sót lại; package không đổi từ 19/11. Đã chuyển `node_modules/.vitest-cache` sang scratchpad nhưng lần chạy ngay sau vẫn lỗi; các lần sau tự hết. **Chưa xác định nguyên nhân**; nghi do môi trường, không do code. |
| `npm test` (ba lần liên tiếp, gồm lần sau thay đổi cuối) | 0 | 5 files, **27/27**: 14 test mới cho `SelfIntroductionPractice` (404 không có nội dung; 401/403/503; chưa ACK thì chưa hiện đáp án/explanation/"saved"; mất ACK → khóa và retry cùng ID/payload ba lần; reload khôi phục đúng user và bỏ bản ghi user khác; 409 stale/reused và 410 → GET lại, không gửi lại, ID mới, baseVersion mới; offline trước submit không gửi; bỏ lượt xóa bản ghi; storage không có token/email) và Workspace sign-out xóa bản ghi retry. Dùng fixture. |
| `npx tsc --noEmit -p tsconfig.json` | 0 | Typecheck gồm trang fixture. |
| `npx vite build --outDir <scratchpad>/web-dist-ui --emptyOutDir` | 0 | Build production ra thư mục tạm, không ghi đè `apps/web/dist/`. Trong output không có trang fixture hay chuỗi "UI fixture". |
| `node <scratchpad>/learn-ui-check.mjs` (Chrome 64-bit headless, CDP, Vite dev `127.0.0.1:5199`) lần 1–2 | 1 | Lỗi ở script: lần 1, bản ghi `hang` còn lại khiến reload hiện đúng "Not confirmed yet" (hành vi đúng) nên script không tìm thấy nút; lần 2, reload chạy đua với bước chờ. Đã sửa script để xóa sessionStorage trước khi điều hướng, và thêm kiểm reload. |
| Cùng script, lần 3 | 0 | Ảnh `activity-320` cho thấy **lỗi CSS thật**: trong `<form>`, rule `.workspace-panel form label/input` làm radio chiếm cả dòng, căn giữa và chữ đậm. Đã sửa bằng selector cụ thể hơn trong `learning.css`. |
| Cùng script sau sửa CSS và copy (lần cuối) | 0 | 34 ảnh ở `artifacts/e3-learning-ui/` (untracked, không đưa vào PR): unit/activity/result/review ở 320/768/1280 và 1280@200% (640 CSS px, DPR 2); submitting/unconfirmed/409/410 ở 320 và 1280@200%; 404/401/403/503 ở 320 và 1280; reload-restored. **Không có tràn ngang** (`scrollWidth ≤ innerWidth` ở mọi ảnh). Trước submit/ACK không có đáp án/explanation/"saved"; submitting/unconfirmed khóa radio; `status`/`alert` đúng. Reload khi đang submitting: cùng `attemptId` và payload, radio đã chọn và bị khóa, storage không có token/email/`@`. |
| Bàn phím trong Chrome thật (CDP `Input.dispatchKeyEvent`) | 0 | Focus nằm ở H1 khi load. Tab tới "Start practice", Enter → focus H1 activity. Tab tới radio, ArrowDown đổi lựa chọn, Space giữ. Tab tới Submit, Enter → focus H1 "Not quite". Outline focus `solid 3px` trên control và option. |
| `mvn -B -q '-Dtest=LearningAttemptPostgresTest,LearningContentPostgresTest,FoundationMigrationTest,ArchitectureTest' test` | 0 | Contract backend trên PostgreSQL nhúng 17.11: Attempt 10/10, Content 1/1, Migration 3/3, Architecture 4/4. Backend không đổi so với nhánh POST. |

Đã xem ảnh activity-320 (trước và sau sửa), unconfirmed-320, result-768, review-1280@200% và unavailable-320. Lần đầu chụp unavailable, font web chưa tải xong nên dùng font dự phòng; đó là thời điểm tải font, không phải lỗi layout.

**Giới hạn:** chưa có Auth/browser E2E thật (đăng nhập, refresh cookie, CSRF, POST tới Spring/PostgreSQL), vì nhánh POST chưa có CI, catalog mặc định khóa publish và stack Compose của người dùng không được restart hoặc áp migration. Zoom 200% chỉ là mô phỏng bằng viewport/DPR, chưa phải zoom chữ của trình duyệt. Chưa thử screen reader thật hay 3–5 người học. Đóng tab sẽ mất bản ghi retry (sessionStorage). Không có ảnh chụp với API thật.

## Chrome, Auth, API và PostgreSQL cô lập — 07/12/2026

### Hai nhánh PR và CI

`git status --short`, `git branch --show-current`, `git worktree list`, `git log -12 --oneline --decorate` và `git ls-remote --heads origin ...` đều exit 0. Một worktree trên `codex/018-e3-learning-ui` tại head bàn giao, khớp remote. Lúc bắt đầu chỉ có `apps/web/dist/` và `artifacts/` untracked. Hai thư mục được giữ nguyên.

| Lát cắt | Base dự kiến xác nhận qua Git | Head | PR / CI tại đúng head |
|---|---|---|---|
| POST | `codex/016-e3-learner-get` · `8a83279ea31d0ef11e67481ae5e9e6533712cef9` (PR #13 open/draft) | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | 0 PR, 0 workflow run, 0 check run, 0 commit status |
| UI | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | `codex/018-e3-learning-ui` · `0f1e853f11f19fae450c41056502c751d2f71e2f` | 0 PR, 0 workflow run, 0 check run, 0 commit status |

GitHub REST công khai trả HTTP 200 cho `pulls?state=all&head=...`, `actions/runs?head_sha=...`, `commits/{sha}/check-runs` và `commits/{sha}/status`, kể cả lần kiểm lại sau browser eval. GitHub trả `pending` với danh sách commit status rỗng. Gate PR/CI mở cho cả hai nhánh. Bằng chứng cuối áp dụng cho diff UI local trên `0f1e853`. Git blob code `489c184883eb076ba6736532f77c325591519b4c`, blob test `d3f3be96d53c70892fbf227ef69c196e7794a17c`. Head và remote giữ nguyên.

### Môi trường và lệnh kiểm

- `docker context show` exit 0 (`desktop-linux`). `docker compose ls --all`, `docker ps -a`, `docker volume ls` và `docker network ls` exit 1 vì pipe Docker Engine không hoạt động. `infra/compose.yaml` khai báo web `5173`, Mailpit `8025`, DB nội bộ `5432` và logical volume `jalish_demo_db`. Môi trường thử dùng tiến trình native loopback với data directory mới dưới `%TEMP%\jalish-e3-browser-0f1e853-e076801f`, độc lập với project, volume và cấu hình Compose có sẵn.
- `python stack.py` (qua `recreate.ps1` khi dựng lại) exit 0. Kiểm `Get-NetTCPConnection -State Listen` và bind thử các cổng trước khi khởi động. Lượt cuối dùng PostgreSQL `56281`, Spring `56282`, Vite `56283`, SMTP `56284`, inbox trong bộ nhớ `56285`, tất cả ở `127.0.0.1`. PostgreSQL 17.11 (Zonky Windows), DB `jalish_e3_e076801f`. Đối chiếu `SHOW data_directory` trước khi migrate hay ghi fixture. Flyway áp dụng V1–V9 và catalog ban đầu trống. Backend chạy Maven 3.9.9 và JDK 23 với target Java 21. Compose của người dùng giữ nguyên. Sau khi dừng, kiểm lại toàn bộ cổng thử và thấy 0 listener. Chính sách thực thi chặn lệnh dọn đệ quy thư mục tạm. Thư mục còn trên đĩa, file cấu hình kết nối sinh riêng đã được bỏ.
- Hai tài khoản tổng hợp `@example.invalid` riêng cho Editor và Publisher đi qua Auth và CMS HTTP để tạo/gửi duyệt/approve/publish fixture. Quyền chỉ gán trong DB cô lập. Learner là tài khoản tổng hợp thứ ba. SMTP chỉ nhận thư cục bộ. Fixture revision 2 dùng SQL qua guard V7/V8 vì CMS chưa có API tạo revision 2. Các bước này kiểm đường kỹ thuật publish/thu hồi fixture.

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `mvn -o -B -q -f <scratch>/source/backend/pom.xml -Pimage -Dmaven.test.skip=true package` | 0 | Jar mới từ `git archive HEAD backend`. Lượt đầu `-DskipTests` exit 1 vì profile `image` bỏ test dependencies nhưng vẫn biên dịch test. Đổi lệnh rồi build lại. |
| `node <scratch>/browser.mjs` trước sửa UI | 1 | Tái hiện mất đường retry khi POST đã commit, browser thiếu ACK, unit bị archive rồi reload. UI đi vào trạng thái empty qua GET 404 dù bản ghi retry còn. Các lần dựng harness trước đó cũng phát hiện lỗi script ở Account reload, câu SQL đếm answer, CSRF của CMS và relay 409. Không dùng các lần đó làm bằng chứng đạt. |
| `node <scratch>/browser.mjs` sau sửa UI và kiểm ảnh cuối | 0 | Chrome 158 headless với profile tạm, Spring và PostgreSQL thật. Lượt cuối bắt đầu từ catalog trống. |
| `mvn -o -B -q -f <scratch>/source/backend/pom.xml test` | 0 | 37/37 trên PostgreSQL nhúng 17.11, gồm Attempt 10, Content 1, Migration 3, Architecture 4. Contract kiểm thêm ownership, CSRF, race `baseVersion`, replay và rollback. Không dùng URL test DB kế thừa. |
| `npm ci --prefer-offline --no-audit`, `npm test`, `node evals/service-worker-cache.mjs`, `npm run build`, `npm audit --audit-level=moderate` | 0 mỗi lệnh | Bản sao web có diff UI cuối. 27/27, service worker gate và TypeScript/Vite build đạt, audit báo 0 lỗ hổng. Output build ở bản sao tạm. |
| `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs`, `node evals/check-compose-required-env.mjs`, `git diff --check codex/017-e3-attempt-progress` | 0 mỗi lệnh | Secret tests 5/5, scan file tracked, Compose kiểm biến bắt buộc ở CLI và whitespace đạt. Compose smoke/migration restart còn mở trong CI. |

### Kết quả đối chiếu browser và DB

Bộ ba trong bảng là `(progress.version, số attempt, số answer)` của learner. Khi chưa có progress row, giá trị đầu là 0.

| Kiểm trong Chrome với backend thật | Kết quả |
|---|---|
| Auth, Account và GET 401/403/404 | Register 202 → SMTP → verify 200 → login 200 → refresh cookie và profile PUT 200 `en → ja` → link Account vào `/learn`. Learner GET chưa đăng nhập trả 401. UI nhận refresh 401 và hướng dẫn đăng nhập. GET trả 403 `PROFILE_INCOMPLETE` trước lưu profile, 404 `UNIT_UNAVAILABLE` trước publish fixture. Bộ ba `0/0/0`. |
| GET 503 rồi 200 | Đổi tên bảng learning trong DB thử để gây lỗi đọc thật, phục hồi bảng rồi chọn “Try again”. GET 200 có `no-store`, progress 0 và không có trường đáp án đúng/giải thích. |
| Submit đầu và result/review | POST 200 có ACK. Bộ ba `0/0/0 → 1/1/1`. Đáp án, giải thích và trạng thái lưu xuất hiện ở result/review sau ACK. |
| Reload khi chờ ACK | Chrome giữ lại phản hồi POST 200 từ Spring sau commit. DB đạt `2/2/2`. Khi chờ, UI khóa radio và chưa hiện đáp án/giải thích/thông báo đã lưu. Reload hiển thị “Not confirmed yet”. Retry gửi đúng ID và cả payload, replay 200 giống response ban đầu, DB giữ `2/2/2`. |
| Mất phản hồi khi tab vẫn mở | Sau POST thực và commit, Chrome chặn phản hồi với lỗi kết nối. UI báo chưa xác nhận. Retry đúng payload trả 200 và giữ `3/3/3`. |
| POST 503 và rollback | Constraint trigger deferred chỉ trong test DB huỷ COMMIT. Spring trả 503 `DEPENDENCY_UNAVAILABLE`. UI chờ xác nhận, DB giữ `3/3/3`. Bỏ trigger rồi retry đúng ID/payload. Commit một lần thành `4/4/4`. |
| 409 stale và 410 retired | Một POST khác commit version 5. Request browser cũ nhận 409 `STALE_PROGRESS`. Revision 2 làm request trên revision 1 nhận 410 `CONTENT_RETIRED`. Cả hai hiển thị alert. Nút “Reload the unit” GET version/revision mới, bỏ chọn radio, không tự POST. Khi learner chọn và nộp trên revision 2, request có ID mới và baseVersion 5. |
| Reload sau archive khi ACK thất lạc | Backend đã commit lượt revision 2 (`6/6/6`). Sau archive + reload, UI xác thực rồi phục hồi bản ghi chờ của đúng user trước learner GET. Retry cùng ID/payload trả 200 và giữ `6/6/6`. “Practise again” tiếp theo gọi GET, nhận 404 và hiện catalog trống. |

**Ảnh và accessibility.** 23 PNG và `browser-final.log` ở `%USERPROFILE%/.codex/visualizations/2026/12/07/01a25002-c6cd-7fc0-b0d8-e2119d4d3d50/jalish-e3-2026-12-07/`, mã harness ở thư mục con `harness/`. Xem `screens/activity-320.png`, `result-768.png`, `review-1280.png`, `410-retired.png`, `unconfirmed-archived-unit.png` và `activity-browser-zoom-200.png`. Unit/activity/result/review đều chụp ở 320/768/1280 CSS px. Đã kiểm bề rộng document và panel. Đặt **page zoom 200%** qua Chrome Appearance, cùng cửa sổ vật lý 1280 px, viewport thực 1262 → 631 CSS px, visual viewport scale 1. Ảnh CDP lấy toàn bộ bề mặt 1262 × 1304 px, thấy nút submit có focus và không tràn ngang. Đã kiểm Tab/Enter, radio ArrowDown/Space, focus H1/radio/submit, tên group/radio tiếng Nhật trong cây accessibility, `lang="ja"`, `status` và `alert`. UI vẫn dùng các token/component hiện có.

**Giới hạn.** `DIRECTION_UNAVAILABLE`, nhánh `409 IDEMPOTENCY_KEY_REUSED`, bỏ lượt và offline trước click submit có bằng chứng UI bằng fixture/component test. Chưa chạy các biến thể UI đó qua browser với API thật trong lượt này. Contract backend riêng kiểm lỗi quyền/hướng, ID/payload, ownership và concurrency. Accessibility dùng DOM/cây AX và bàn phím Chrome. Còn thiếu screen reader thực và thử với 3–5 người học. Retry record còn giới hạn theo tab. ADR 0007 vẫn Proposed, quyết định trường lạ `userId`, Publisher học liệu thật và reviewer kỹ thuật độc lập đều còn mở.

## Rà diff trước khi push UI — 07/12/2026

Rà đúng bảy file tracked trên nhánh UI, từ head `0f1e853f11f19fae450c41056502c751d2f71e2f`. Mã chạy giữ blob `489c184883eb076ba6736532f77c325591519b4c` của lần Chrome E2E ở trên. Đã đối chiếu `browser-final.log` và xem lại ảnh chờ ACK sau archive ở 320 CSS px và activity ở page zoom 200%. Bài test component mở rộng giữ Auth/ACK ở trạng thái chờ để kiểm thứ tự xác thực, bỏ qua learner GET khi còn lượt chờ của đúng user, giữ nguyên ID/payload, và chỉ hiện kết quả khi có ACK. Test riêng xác nhận bản ghi của user khác bị bỏ, learner GET vẫn chạy và UI không gửi lại POST của người đó.

| Lệnh | Exit | Kết quả và phạm vi |
|---|---:|---|
| `npm test` tại `apps/web` | 0 | 28/28 trong 5 file. Test component dùng jsdom và API mock, gồm reload sau thu hồi, ACK và ownership của bản ghi retry. |
| `npm run build -- --outDir <thư mục tạm mới>` | 1 | Sandbox chặn esbuild đọc cấu hình với config loader mặc định. |
| `npm run build -- --configLoader runner --outDir <thư mục tạm mới>` | 0 | TypeScript và Vite production build đạt. Không ghi vào `apps/web/dist/`. |
| `node evals/service-worker-cache.mjs` tại `apps/web` | 0 | Kiểm cache offline shell bằng harness của repo. |
| `mvn -o -B -q -f <bản sao tạm>/backend/pom.xml test` | 1 | Maven trong sandbox không đọc được dependency Spring Boot từ cache mặc định. |
| `mvn -o -B -q -Dmaven.repo.local=<cache cục bộ> -f <bản sao tạm>/backend/pom.xml test` | 0 | 37/37, gồm 10 test attempt. Backend trùng head POST `80182969a10e38da3b7c52ef8f2e354c40438979`. Maven 3.9.9, Java 23 target 21, PostgreSQL nhúng 17.11. Kiểm ownership, idempotency, `baseVersion`, race, replay, response trước submit và rollback, gồm lỗi tại COMMIT. Bỏ `JALISH_TEST_DB_URL` trong tiến trình test để dùng DB cô lập. |
| `npm audit --audit-level=moderate --fetch-retries=0` | 1 | Lượt sandbox không kết nối được registry. |
| `npm audit --audit-level=moderate --fetch-retries=0 --cache ../../.npm-cache` với quyền mạng | 0 | Registry báo 0 lỗ hổng cho lockfile hiện tại. |
| `node --test evals/check-repo-secrets.test.mjs` và `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | 5/5 gate tests, scan file Git tracked. |
| `node evals/check-compose-required-env.mjs` | 1 trong sandbox, 0 ngoài sandbox | Compose CLI cần truy cập bản cài của người dùng. Lần chạy sau xác nhận hành vi với key thiếu và key tổng hợp qua `config --quiet`. Không khởi container. |
| `git diff --check codex/017-e3-attempt-progress` và `git diff --cached --check` | 0 mỗi lệnh | Kiểm whitespace theo base UI và theo index. |

Compose smoke và migration restart của workflow vẫn cần runner CI. Chrome E2E ở mục trên dùng Spring, PostgreSQL và Auth thật, với học liệu và tài khoản tổng hợp trong DB thử. Trang `/learn-fixture.html` và test component mô phỏng response. Tài khoản Publisher tổng hợp chỉ xác nhận đường đi kỹ thuật qua CMS. Review học liệu độc lập vẫn mở.

GitHub REST công khai trước push trả 0 PR, 0 workflow run và 0 check run cho POST `80182969a10e38da3b7c52ef8f2e354c40438979` và head UI cũ `0f1e853f11f19fae450c41056502c751d2f71e2f`. Commit status tổng hợp là `pending` với danh sách status rỗng. Chưa có URL PR hoặc run ID để ghi. Khi có PR, đối chiếu `base.ref`, `head.sha`, trạng thái draft và bốn job `credential-gate`, `backend`, `frontend`, `compose-smoke` của đúng run. Ghi PR URL, head SHA, run ID, kết quả và giới hạn vào mục này và `handoff.md`.

## Đối chiếu trước khi mở draft PR — 07/12/2026

Kiểm GitHub công khai lúc 18:02 (UTC+7). Hai URL nhận được dẫn tới trang compare. GitHub REST liệt kê PR đến #13, draft learner GET. Các nhánh POST và UI có đúng SHA yêu cầu trên origin. Git xác nhận quan hệ xếp tầng. Vẫn thiếu PR để xác nhận `base.ref` thực tế, trạng thái draft và CI.

| Lát cắt | Base theo compare | Head trên origin | PR URL / run ID | `credential-gate` | `backend` | `frontend` | `compose-smoke` |
|---|---|---|---|---|---|---|---|
| POST | `codex/016-e3-learner-get` | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | Chưa có / chưa có | Chưa có run | Chưa có run | Chưa có run | Chưa có run |
| UI | `codex/017-e3-attempt-progress` | `codex/018-e3-learning-ui` · `dd43607658574588702bc2953d4a3ea834243032` | Chưa có / chưa có | Chưa có run | Chưa có run | Chưa có run | Chưa có run |

| Lệnh hoặc truy vấn | Exit / HTTP | Kết quả và giới hạn |
|---|---|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log -12 --oneline --decorate` | 0 mỗi lệnh | Một worktree UI ở `dd43607`. Lúc bắt đầu chỉ có `apps/web/dist/` và `artifacts/` untracked. |
| `git ls-remote origin` với ba ref nhánh và `refs/pull/1[3456789]/head` | 0 | Ba SHA của origin khớp local. Trong phạm vi PR được kiểm chỉ có ref #13. |
| `git merge-base --is-ancestor <base> <head>` và `git rev-list --left-right --count <base>...<head>` cho từng cặp | 0 mỗi lệnh | POST hơn GET 3 commit. UI hơn POST 2 commit. Cả hai base đều là tổ tiên của head. |
| `Invoke-RestMethod` với `pulls?state=all&head=<owner:branch>` | 0 / 200 cho mỗi nhánh | 0 PR cho head branch POST và UI của repo. |
| `Invoke-WebRequest` với `pulls?state=all` và `pulls/{number}` | 0 / 200 cho danh sách và #13, 404 cho #14 và #15 | Đối chiếu danh sách toàn repo và PR learner GET đang draft. |
| `Invoke-WebRequest` với `actions/runs?head_sha=<sha>&event=pull_request` và `commits/<sha>/check-runs` | 0 / 200 cho cả hai truy vấn ở mỗi SHA | Mỗi SHA có 0 workflow run và 0 check run. Chưa có job log để chẩn đoán hay kết luận CI. |
| Truy vấn lại bằng `Invoke-RestMethod`, rồi `git ls-remote origin 'refs/pull/*/head'` | 1 và 0 | REST công khai chạm giới hạn lượt đọc. Git vẫn chỉ thấy các PR #1–#13 và không có PR ref trỏ tới hai SHA cần kiểm. |
| `git diff --check` và `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Kiểm diff tài liệu và scan file Git tracked. |

Bằng chứng kỹ thuật đã có cho POST là 37/37 backend tests trên PostgreSQL nhúng 17.11, gồm 10 test attempt. UI có 28/28 web tests và Chrome E2E trước đó với Auth, Spring và PostgreSQL cô lập. Test component và trang fixture UI mô phỏng response. E2E dùng tài khoản Publisher tổng hợp để đi qua luồng CMS trong DB thử. Duyệt học liệu cần Publisher thật. Lượt này chỉ cập nhật tài liệu và không chạy lại browser E2E, chụp ảnh, can thiệp Compose hay sửa code. Bảng gate cho từng PR nằm trong [handoff.md](handoff.md).

## CI đã xác minh trên hai draft PR — 07/12/2026

Đối chiếu lúc 18:24 (UTC+7). GitHub REST trả `state=open` và `draft=true` trên cả hai PR. Các SHA của base/head khớp ref trên `origin`. Hai run `demo-slice` là attempt 1, event `pull_request`, liên kết với đúng số PR và head SHA. Mỗi job đều có cùng `head_sha` với run và kết luận `completed/success`.

| PR | Base · SHA | Head · SHA | Run ID và kết quả |
|---|---|---|---|
| [POST #14](https://github.com/nguyendingluong20225878/JaLish/pull/14) | `codex/016-e3-learner-get` · `8a83279ea31d0ef11e67481ae5e9e6533712cef9` | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | [47807967507](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47807967507) · 4/4 |
| [UI #15](https://github.com/nguyendingluong20225878/JaLish/pull/15) | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | `codex/018-e3-learning-ui` · `dd43607658574588702bc2953d4a3ea834243032` | [47808044094](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47808044094) · 4/4 |

| Job | POST #14 | UI #15 | Phạm vi bước đã đạt trên runner |
|---|---|---|---|
| `credential-gate` | success · `146590706386` | success · `146590972325` | Secret gate và test của gate, Compose required-env, whitespace theo base PR. |
| `backend` | success · `146590826993` | success · `146591098506` | `mvn -B test` với Java 21 và PostgreSQL 17.12. |
| `frontend` | success · `146590826916` | success · `146591098507` | `npm ci`, audit, web test, service worker cache và production build. |
| `compose-smoke` | success · `146590826922` | success · `146591098548` | Compose build, demo/auth smoke, structured logs, migration restart, readiness và DB outage contract. |

| Lệnh hoặc truy vấn | Exit / HTTP | Kết quả |
|---|---|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log -12 --oneline --decorate` | 0 mỗi lệnh | Worktree UI tại `dd43607`. Hai diff tài liệu local đã được rà, cùng hai thư mục untracked có từ trước. |
| `git ls-remote origin` với ba branch ref và `refs/pull/14/head`, `refs/pull/15/head` | 0 | Xác nhận các SHA hiện hành của base và head. |
| `Invoke-WebRequest` với `pulls/{number}`, `actions/runs?head_sha=<sha>&event=pull_request` và `actions/runs/{run_id}/attempts/1/jobs` | 0 / 200 | Đọc trạng thái Draft, run của từng PR, job ID và kết luận từng bước. |
| `git diff --check`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Gate local cho phần cập nhật tài liệu. |

Hai run có cảnh báo deprecation về action dùng Node.js 20 và `actions/setup-java@v4`. Cả bốn job của mỗi run vẫn đạt. Tại lần đối chiếu 18:24, phần tài liệu ghi kết quả còn ở worktree local. CI trong bảng áp dụng cho các head đã ghi. Compose chạy ở runner CI riêng và dùng smoke scripts của repo. Browser E2E với Auth/Spring/PostgreSQL cô lập, fixture UI mô phỏng response và review học liệu là các nguồn bằng chứng riêng. Lượt đối chiếu này không chạy lại E2E. Publisher tổng hợp chỉ kiểm workflow CMS trong DB thử. Screen reader thực, Publisher khác tác giả, reviewer kỹ thuật độc lập và thử với 3–5 người học còn mở.

## UI xếp lại trên POST strict request — 07/12/2026

POST [run 47815083372](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47815083372) đạt 4/4 ở `ce474de0aef957b19e0d7bc13a784b0991b3405f`. Xác minh origin trước rebase: head UI cũ `ad0389d0752d8dc224c8118a9b6da4f05b614635`, base POST mới `ce474de0aef957b19e0d7bc13a784b0991b3405f`. Rebase ba commit UI trong worktree riêng, không có conflict. `git range-diff` xác nhận các patch UI được giữ, với ngữ cảnh lưu giữ trong spec cập nhật theo base. `git diff --exit-code ad0389d HEAD -- apps/web` và `git diff --exit-code ce474de HEAD -- backend` đều exit 0. Payload UI vẫn gồm sáu trường.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git ls-remote --heads origin`, `git rebase --onto ce474de 8018296`, `git merge-base --is-ancestor ce474de HEAD`, `git range-diff` hai dải commit | 0 mỗi lệnh | Đúng nhánh, đúng base POST đã qua CI. Worktree content giữ mốc cũ. |
| `npm ci --prefer-offline --no-audit`, `npm test`, `node evals/service-worker-cache.mjs`, `npm run build -- --configLoader runner --outDir <dist trong worktree UI>`, `npm audit --audit-level=moderate` | 0 mỗi lệnh | Web 28/28, service worker và build đạt, audit báo 0 lỗ hổng. Dist build nằm trong worktree UI riêng. |
| `mvn -o -B -q -Dmaven.repo.local=<cache cục bộ> test` trong `backend/` | 0 | Backend 38/38 với PostgreSQL nhúng 17.11. |
| `git diff --check`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace và scoped secret gate. |

Lượt này kiểm hợp đồng và build sau rebase. Chưa chạy lại E2E hay kiểm screen reader. Các gate Publisher, reviewer độc lập và thử với 3–5 người học vẫn mở.

## CI sau push tài liệu UI và packet học liệu draft — 07/12/2026

Rà lại CI của `8018296` và `dd43607` trước khi ghi commit. Cả #14 và #15 vẫn Draft và bằng chứng khớp run/job đã ghi ở trên. Chuyển hai câu về thời điểm local sang thì quá khứ để giữ đúng mốc lịch sử. Commit `ad0389d0752d8dc224c8118a9b6da4f05b614635` chỉ chứa `evals.md` và `handoff.md`, đã push lên UI.

| PR tại thời điểm bàn giao | Head | Run | `credential-gate` | `backend` | `frontend` | `compose-smoke` |
|---|---|---|---|---|---|---|
| [POST #14 Draft](https://github.com/nguyendingluong20225878/JaLish/pull/14) | `80182969a10e38da3b7c52ef8f2e354c40438979` | [47807967507](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47807967507) · 4/4 | success · `146590706386` | success · `146590826993` | success · `146590826916` | success · `146590826922` |
| [UI #15 Draft](https://github.com/nguyendingluong20225878/JaLish/pull/15) | `ad0389d0752d8dc224c8118a9b6da4f05b614635` | [47811805678](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47811805678) · 4/4 | success · `146603843755` | success · `146603943913` | success · `146603943895` | success · `146603943897` |

Run mới của #15, attempt 1, hoàn tất lúc 18:38 (UTC+7). GitHub trả event `pull_request` gắn với #15 và cả bốn job đều báo đúng head `ad0389d`. Sau đó tách `codex/019-e3-self-introduction-content-draft` từ commit này. Packet, chỉnh ADR và hai cập nhật workstream ở worktree của nhánh mới. GitHub CI trong bảng xác nhận các head đã push của #14/#15. Packet đang chờ biên tập và xác nhận quyền theo [hướng dẫn Content](../../content/README.md).

| Lệnh hoặc kiểm | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log -12 --oneline --decorate` | 0 mỗi lệnh | Xác nhận đúng worktree và hai diff local trước khi commit. |
| `git diff --check`, `git diff --cached --check`, `node evals/check-repo-secrets.mjs` trên nhánh UI | 0 mỗi lệnh | Diff tài liệu qua whitespace và scoped secret gate. Index có đúng hai tài liệu. |
| `git commit -m 'docs(e3): record verified CI for stacked learning PRs'`, `git push origin HEAD:refs/heads/codex/018-e3-learning-ui` | 0 mỗi lệnh | Commit/push `ad0389d` tới đúng nhánh UI. |
| `Invoke-RestMethod` tới `pulls/{number}`, `actions/runs?head_sha=<sha>&event=pull_request`, `actions/runs/47811805678` và jobs của run tương ứng | 0 | Đối chiếu Draft, head, liên kết PR và kết luận bốn job của từng SHA trong bảng. |
| `git switch -c codex/019-e3-self-introduction-content-draft ad0389d0752d8dc224c8118a9b6da4f05b614635` | 0 | Tạo nhánh từ head UI đã xác nhận. Worktree giữ các thư mục untracked có từ trước. |
| `git diff --check`, `node evals/check-repo-secrets.mjs` trên nhánh content | 0 mỗi lệnh | Kiểm diff tài liệu tracked. |
| Kiểm một lần với `node --input-type=module` và `scanCandidate` | 0 | Kiểm riêng packet chưa tracked: một mục tiêu, một MCQ, ba lựa chọn, một key khớp, learner copy EN/JA, hồ sơ quyền theo thành phần, liên kết local, whitespace và mẫu secret đã biết. Không xác minh chuyên môn hoặc quyền. |
| `git hash-object workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md` | 0 | Blob của bản nháp đã rà: `dcf5b6b66c124ab50e675cae554bdbebfbdda350`. |

Đã rà tĩnh cách phân câu, vai giao tiếp và ranh giới learner copy/feedback. Packet không đi vào app, catalog hay DB. Lượt này không chạy browser E2E, không test screen reader, không chạy Compose local và không có review học thuật hoặc xác nhận quyền. Phần diễn giải ADR 0007 giữ trạng thái Proposed. POST giữ hành vi hiện hành với trường lạ `userId`.

## Chỉnh feedback packet local và định hướng lưu giữ — 07/12/2026

Giữ prompt, ba lựa chọn và N5 đề xuất. Feedback sau ACK khớp nguyên văn chỉ dẫn của chủ dự án. Hai tài liệu Japan Foundation hỗ trợ đối chiếu tự giới thiệu, câu hỏi với `さん` và `か`, và giới thiệu người khác với `こちら`. Đây là nguồn kiểm cách dùng. Packet vẫn là nháp AI có chỉ dẫn biên tập, chờ rà từng thành phần và xác nhận quyền sử dụng, sửa, phân phối. Không tạo CMS revision hay PR content.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git diff --check`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace và scoped secret gate trên file tracked. |
| Kiểm riêng packet với `node --input-type=module` và `scanCandidate` | 0 | So khớp nguyên văn prompt, ba lựa chọn và feedback, nhãn N5 đề xuất, trạng thái quyền, hai nguồn Japan Foundation và checklist trống. Kiểm tĩnh. |
| `git hash-object workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md` | 0 | Blob bản local: `0c182387a33bcfe82ce34e63f5fdafb9081f6b36`. |

ADR 0007 vẫn Proposed với ưu tiên B khi đủ điều kiện. UUID và `request_hash` còn có thể cho phép liên kết lại sau khi tách định danh. Chưa chốt thị trường, hạn giữ, backup và kết quả replay sau xóa. Lượt này chỉnh tài liệu, chưa làm migration, job hay API xóa.

Đối chiếu ref sau push bằng `git ls-remote origin` exit 0. GitHub REST qua `Invoke-RestMethod` exit 0 xác nhận [#14 Draft](https://github.com/nguyendingluong20225878/JaLish/pull/14) head `ce474de0aef957b19e0d7bc13a784b0991b3405f`, [run 47815083372 4/4](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47815083372), và [#15 Draft](https://github.com/nguyendingluong20225878/JaLish/pull/15) head `a3f2af0ce14adadcada15ab961e56869fc866f64`, [run 47815928333 4/4](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47815928333). Kết quả và lệnh chi tiết được ghi trong `evals.md` và `handoff.md` ở worktree POST/UI tương ứng. Content 019 vẫn dựa trên `ad0389d`. CI của hai PR áp dụng cho các SHA đã push, còn packet và các chỉnh sửa local cần đồng bộ ở lượt content sau.

## Packet N5 chờ Content owner, pair đề xuất và screen reader — 07/12/2026

**Trạng thái đối chiếu.** GitHub REST (`curl` tới `pulls/14`, `pulls/15`, `commits/<sha>/check-runs`) exit 0: [#14](https://github.com/nguyendingluong20225878/JaLish/pull/14) Draft, head `ce474de0aef957b19e0d7bc13a784b0991b3405f`, base `codex/016-e3-learner-get` `8a83279`; [#15](https://github.com/nguyendingluong20225878/JaLish/pull/15) Draft, head `a3f2af0ce14adadcada15ab961e56869fc866f64`, base `codex/017-e3-attempt-progress` `ce474de`. Cả hai head có 4/4 check `success` (`credential-gate`, `backend`, `frontend`, `compose-smoke`). SHA không đổi so với bàn giao.

**Nhánh content.** `codex/019-e3-self-introduction-content-draft` chỉ có ở local (`git ls-remote origin "refs/heads/codex/019*"` rỗng), vẫn ở `ad0389d`. `git merge-base --is-ancestor ad0389d a3f2af0` exit 1: UI đã rebase lên POST strict. Khác biệt `ad0389d..a3f2af0` là code POST strict và các mục tài liệu nối thêm ở `evals.md`, `handoff.md`, `intent.md`, `review-checklist.md`, `spec.md`; không chạm packet hay ADR 0007. Biên tập packet (file chưa tracked) không phụ thuộc base, nên **không đồng bộ lượt này**: không reset/stash/rebase, không push. Mốc đồng bộ: sau khi Content owner trả lời bảng xác nhận trong packet, tạo nhánh content mới từ `a3f2af0` (hoặc head UI mới hơn đã qua CI) trong worktree riêng, áp `git diff ad0389d -- docs/adr/0007-learning-history-retention.md workstreams/011-e3-self-introduction/` bằng `git apply --3way`, chép packet, giải xung đột ở phần nối cuối `evals.md`/`handoff.md`, rồi kiểm `git range-diff`/`git diff a3f2af0` trước commit.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log --oneline -8`, `git fetch origin --prune`, `git branch -vv` | 0 mỗi lệnh | Đúng worktree 019; worktree POST `ce474de` và UI `a3f2af0` giữ nguyên; `apps/web/dist/`, `artifacts/` không bị chạm. `gh` không có trên máy nên dùng REST công khai. |
| Đọc V3, V4, V7, `ContentService`, `JdbcContentService`, `LearningContentService`, `JdbcLearningContentService`, component học tại `a3f2af0` | — | Rút ràng buộc CMS ghi vào packet §3–4: pair một nguồn chung, không có `referenceNote`, example không lưu reading; provenance unit chỉ `original`; attribution được trả cho learner trước submit. |
| Đọc PDF Irodori Starter L3 (L3-1–3, L3-14–16) và Marugoto Elementary 1 A2 Activities/Lesson review trang 5 | — | Xác nhận `[name]です` và lược 私 (L3-14), `さんですか` và không dùng さん cho tên mình (L3-16), `こちらは…さんです` giới thiệu người khác (Marugoto A2 Can-do 37). Không tìm thấy こちら trong các trang L3 đã đọc; chưa rà toàn bài. Không nhập văn bản nguồn. |
| `node <scratchpad>/check-packet.mjs <repo>` (script tạm ngoài repo, dùng `scanCandidate` của secret gate) | 0 | Prompt, ba option, B đúng và feedback khớp nguyên văn; không chữ Việt trong learner copy; không UUID bịa; nhãn N5 đề xuất; ô quyền còn “chờ xác nhận”; liên kết local tồn tại; không trailing whitespace; 0 secret finding. Kiểm tĩnh, không xác minh chuyên môn hay quyền. |
| `git diff --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | xem bảng cuối mục | Gate trên tài liệu tracked đã sửa. |

**Rà nghĩa EN↔JA (tự rà, không thay Publisher).** B `ミナです。` thực hiện đúng hành động “give your own name” trong vai Mina; A là câu hỏi xác nhận tên người đối diện; C giới thiệu một người tên Mina với người khác. Prompt không chứa dấu hiệu bề mặt của đáp án. Giới hạn: người rà là AI, không phải người bản ngữ hay Publisher; A và C cùng chứa `さん` nên câu hỏi không chẩn đoán riêng hai lỗi; nhãn N5 chỉ là ước lượng (nguồn dùng thang 入門/A2 của JF, không phải JLPT).

**Screen reader thực: chưa kiểm, gate vẫn mở.** Máy chỉ có Narrator (`C:\Windows\System32\Narrator.exe`); không có NVDA hay JAWS. Phiên agent không có công cụ điều khiển desktop hay ghi lại lời đọc, và bật Narrator sẽ chiếm bàn phím/âm thanh trên desktop đang dùng của chủ dự án. Vì vậy không khởi động môi trường Auth/Spring/PostgreSQL thử cho bước này và không sửa UI. Accessibility tree, kiểm bàn phím và test component trước đây **không** được tính là screen reader test đạt. Ghi nhận cần kiểm: `explanationEn` là văn bản thuần chứa câu Nhật, UI render trong `<p>` không có `lang="ja"`, nên giọng đọc tiếng Anh có thể đọc sai ba câu Nhật trong feedback (chưa tái hiện).

### Kịch bản kiểm screen reader thủ công cho `/learn`

Môi trường: Auth/Spring/PostgreSQL thử cô lập khỏi Compose người dùng (theo mục E2E trước đây), tài khoản thử, học liệu tổng hợp trong DB thử; không dùng packet này như nội dung đã duyệt. Chạy Narrator (Win+Ctrl+Enter) với Edge, và nếu có, NVDA với Chrome/Firefox. Ghi lại nguyên văn lời đọc hoặc bật Speech Viewer của NVDA; ghi phiên bản screen reader, trình duyệt, SHA UI.

| # | Thao tác | Kỳ vọng nghe được |
|---|---|---|
| 1 | Mở `/learn`, chờ tải | Heading “Loading your unit” rồi tiêu đề unit được đọc khi focus chuyển tới heading. |
| 2 | Tab tới “Start practice”, Enter | Focus tới heading unit; prompt đọc được bằng phím đọc tiếp. |
| 3 | Tab vào nhóm lựa chọn | Đọc legend “Choose one answer”, vai “radio”, “1 of 3”; câu Nhật được đọc bằng giọng Nhật (`lang="ja"`). |
| 4 | Mũi tên lên/xuống, Space | Chọn đổi đúng một radio; trạng thái “checked” được đọc. |
| 5 | Tab tới “Submit answer” trước khi chọn | Nút được báo “unavailable/dimmed”. |
| 6 | Submit | Heading “Saving your answer”; status “Saving your answer… The result appears after the server confirms it.”; radio bị khóa; không có đáp án/feedback trước ACK. |
| 7 | Mất mạng trước submit, rồi lặp lại với mất phản hồi sau khi request đã gửi | Trước gửi: alert “You are offline. Your choice is kept…”. Mất ACK: heading “Not confirmed yet” và alert được đọc một lần; “Retry to check” và “Discard this attempt” đạt được bằng Tab. |
| 8 | Bật mạng, “Retry to check” | Cùng attempt; heading “Correct”/“Not quite”; status “Practice saved by the server · In progress” được đọc; ký hiệu ✓/↻ không bị đọc. |
| 9 | Nghe feedback và “Correct answer” | Ghi lại cách đọc ba câu Nhật trong `explanationEn` (rủi ro thiếu `lang`). |
| 10 | “Review this question” | Heading “Review”; đáp án đúng và “You chose” đọc rõ; “Practise again” đạt được. |
| 11 | Gây 409 `STALE_PROGRESS` (nộp từ tab thứ hai) | Heading “Your progress changed” và alert được đọc; “Reload the unit” hoạt động; đáp án cũ không tự gửi lại. |
| 12 | Gây 410 (thu hồi revision trong DB thử) | Heading “This question has changed” và alert; reload về trạng thái hợp lệ. |
| 13 | Lỗi tải/401/403/404 | Lần lượt nghe “The unit could not be loaded”/“Sign in to practise”/“Your learning profile is needed”/“No reviewed unit yet”. |

Đạt khi mọi bước nghe được đúng thông tin, không thông báo lặp hoặc mất, focus không bị kẹt. Chỉ sửa lỗi UI tái hiện được, chạy lại test/build và CI đúng SHA nếu push lên #15.

| Gate cuối lượt | Exit | Kết quả |
|---|---:|---|
| `git diff --check` | 0 | Không lỗi whitespace trên ADR 0007, `evals.md`, `handoff.md`. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5 pass. |
| `node evals/check-repo-secrets.mjs` | 0 | Credential gate đạt cho file tracked; packet chưa tracked được quét riêng bằng `scanCandidate`. |
| `git hash-object workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md` | 0 | Blob bản chờ Content owner: `2693a4fac02b0d35b59eaf215c3fefce2b1a8f90` (trước đó `0c182387a33bcfe82ce34e63f5fdafb9081f6b36`). |

Không chạy test web/backend vì lượt này không đổi code. Không commit, không push; packet chưa tracked theo hướng dẫn Content.

## Packet N5 bản biên tập cuối chờ Content owner — 07/12/2026

**Trạng thái đối chiếu.** GitHub REST (`curl` tới `pulls/14`, `pulls/15`, `commits/<sha>/check-runs`) exit 0: #14 Draft, head `ce474de0aef957b19e0d7bc13a784b0991b3405f`; #15 Draft, head `a3f2af0ce14adadcada15ab961e56869fc866f64`; mỗi head 4/4 check `success`. Nhánh 019 vẫn chỉ ở local tại `ad0389d`, chưa đồng bộ; mốc và quy trình đồng bộ giữ như mục trước.

**Thay đổi packet.** Biên tập theo lựa chọn của chủ dự án: giữ mục tiêu, prompt, ba option theo thứ tự A/B/C với B đúng, dấu `。` ở A, nhãn “N5 đề xuất” và feedback nguyên văn; lược `私は` chỉ trong ghi chú biên tập. Pair chốt một sense “nói tên của chính mình”: lemma `I'm [name]`/`[name]です` (nhãn biên tập nội bộ, CMS không có slot thật), `expression`, display `I'm Mina.`/`ミナです。`, reading `ミナです`, example `I'm Ken.` ↔ `ケンです。`. Bước Notice với tên Ken là đề xuất cho PR nội dung/UI sau, không thêm schema. Provenance theo title, objective, prompt, explanation, từng option và pair. Đề xuất `attribution` chung `JaLish` và mã nội bộ `JALISH-ORIGINAL`, có định nghĩa rõ không phải giấy phép mở. Tác giả, `sourceKind`, `rightsBasis`, license và attribution đều CHƯA XÁC NHẬN. Bảng 10 câu được rút thành phiếu hai câu hỏi.

**Sửa câu sai.** Mục trước ghi kiểm “không chữ Nhật trong copy trước submit”; câu này sai vì ba option tiếng Nhật phải hiện trước submit, và đã được bỏ khỏi bảng. Đúng là: trước ACK, response và UI không lộ đáp án đúng, `isCorrect`, explanation hay provenance nội bộ; learner thấy title, objective, prompt, ba option và attribution công khai. Script cũ chỉ kiểm title/objective/prompt không có chữ Nhật. Packet cũng sửa câu “độ dài không gợi đáp án”: B ngắn nhất, giới hạn này được ghi cho Publisher. Rà `handoff.md` không thấy câu tương tự.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log --oneline -3` | 0 mỗi lệnh | Đúng worktree 019; worktree POST/UI, `apps/web/dist/`, `artifacts/` giữ nguyên. |
| Đọc `ContentService.Create`, `JdbcContentService.create`, V3/V4/V7 | — | Đối chiếu tên trường pair và cột lưu: `englishDefinition` vào cả sense EN và `pair_revisions.definition_en`; `japaneseSenseDefinition` vào sense JA; example không nhận reading; một nguồn chung cho pair. |
| `node <scratchpad>/check-packet.mjs <repo>` | 0 | Learner copy và thứ tự option khớp; copy tiếng Anh trước submit không nhắc `さん`/`か`/`こちら`; feedback nguyên văn; giá trị pair khớp lựa chọn; không có `[name]` trong display, reading, example, definition, usage note, context; ba câu Notice; không chữ Việt trong chuỗi EN/JA; tám hàng provenance đều còn CHƯA XÁC NHẬN cho tác giả/quyền; hai câu hỏi phiếu còn trống; không UUID; định nghĩa mã nội bộ; liên kết local; whitespace; 0 secret finding. |
| Cùng script trên bản sao tạm có feedback thêm câu `私は` và display `[name]です。` | 1 | Kiểm âm tính: báo đúng ba lỗi (feedback, display/reading, `[name]`). |

Kiểm tĩnh chỉ cho biết packet khớp lựa chọn đã ghi. Nó không chứng minh quyền đã được xác nhận, mức N5, chất lượng EN/JA hay khả năng truy cập. Screen reader thực, Publisher EN/JA khác tác giả, reviewer kỹ thuật độc lập và thử với 3–5 người học vẫn là gate mở. Không commit, không push, không tạo CMS revision.

| Gate cuối lượt | Exit | Kết quả |
|---|---:|---|
| `git diff --check` | 0 | Không lỗi whitespace trên file tracked đã sửa. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5 pass. |
| `node evals/check-repo-secrets.mjs` | 0 | Credential gate đạt cho file tracked; packet chưa tracked được quét bằng `scanCandidate` trong script trên. |
| `git hash-object workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md` | 0 | Blob bản chờ Content owner: `d4a8e97524ac92799f06beb3c59e69d172db5d2d` (trước đó `2693a4fac02b0d35b59eaf215c3fefce2b1a8f90`). |

## Hồ sơ provenance packet N5 với giá trị đã chọn — 07/12/2026

**Trạng thái đối chiếu.** GitHub REST (`curl` tới `pulls/14`, `pulls/15`, `commits/<sha>/check-runs`) exit 0: #14 Draft `ce474de0aef957b19e0d7bc13a784b0991b3405f`, #15 Draft `a3f2af0ce14adadcada15ab961e56869fc866f64`, mỗi head 4/4 `success`. Nhánh 019 vẫn local ở `ad0389d`, chưa đồng bộ.

**Thay đổi packet.** Ghi giá trị chủ dự án đã chọn: `authorName`/`sourceAuthor` = `nguyendingluong20225878` (tên hiển thị công khai, không phải tên pháp lý), `attribution` = `JaLish` cho mọi thành phần unit, `licenseCode` = `JALISH-ORIGINAL` (mã quyền nội bộ, không phải giấy phép mở hay xác nhận quyền tự động). `referenceNote` của tám thành phần nêu AI hỗ trợ soạn nháp; với các thành phần có đối chiếu, nêu tài liệu Japan Foundation chỉ dùng để kiểm cách dùng, không nhập văn bản hay asset. `sourceKind=original` và `rightsBasis` vẫn CHỜ XÁC NHẬN cho từng thành phần và pair; câu `rightsBasis` đề xuất giữ chỗ `<YYYY-MM-DD>`. Phiếu §5 rút còn đúng một câu hỏi; các ô ghi nhận vẫn CHỜ XÁC NHẬN.

**Rà nhất quán với contract (đọc `JdbcContentService` `create`/`review`/`detail`/`search`).** Lemma `[name]` không vào response public: detail và search chỉ đọc display, reading, definition, usage note, context và example. Display/reading/example nhất quán với một sense. Phát hiện màn review CMS cũng không trả lemma, `partOfSpeech` hay định nghĩa sense JA. Cách sửa ít thay đổi nhất: thêm vào checklist Publisher, không đổi contract. Ghi giới hạn: `create` dùng lại lexeme nhưng luôn tạo sense mới mỗi pair. Lemma phải dùng nháy ASCII nhất quán, vì chuẩn hóa chỉ đổi chữ thường. Ghi thứ tự nhập: CMS bắt buộc đủ provenance và chỉ nhận `original` khi tạo draft, nên không tạo draft trước xác nhận.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git status --short`, `git branch --show-current`, `git worktree list`, `git log --oneline -2` | 0 mỗi lệnh | Đúng worktree 019; POST/UI worktree, `apps/web/dist/`, `artifacts/` giữ nguyên. |
| `node <scratchpad>/check-packet.mjs <repo>` | 0 | Ngoài các kiểm trước: tám hàng provenance có `sourceKind` và `rightsBasis` CHỜ XÁC NHẬN; `referenceNote` nêu AI hỗ trợ và không nhập, nguồn JF chỉ để kiểm cách dùng, dưới 2000 ký tự; tên/attribution/mã chung cho mọi hàng unit; pair dùng `sourceAuthor` và mã đã chọn; câu hỏi duy nhất khớp nguyên văn; bốn ô ghi nhận còn chờ; không còn nhãn cũ. |
| Cùng script trên bản sao tạm có `rightsBasis` bị điền sẵn và câu hỏi bị sửa | 1 | Kiểm âm tính báo đúng hai lỗi. |
| `git diff --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, scan file tracked. |
| `git hash-object workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md` | 0 | Blob: `2ecd3ca705b6a76f7405b9de6523febaf3254525` (trước đó `d4a8e97524ac92799f06beb3c59e69d172db5d2d`). |

Không đổi code nên không chạy backend/web/browser test. Giá trị đã chọn không phải bằng chứng quyền. Lời xác nhận của Content owner, Publisher EN/JA khác tác giả, screen reader thực, reviewer kỹ thuật độc lập và thử với 3–5 người học vẫn mở. Không commit, push hay tạo CMS revision.

## Xác nhận quyền packet N5 và đồng bộ lên UI #15 — 07/12/2026

**Xác nhận.** Content owner `nguyendingluong20225878` đọc packet blob `2ecd3ca705b6a76f7405b9de6523febaf3254525` rồi xác nhận quyền sử dụng, sửa và phân phối trong JaLish cho title, objective, prompt, explanation, ba option và toàn bộ pair. Nội dung có AI hỗ trợ soạn nháp, không nhập văn bản hay asset từ nguồn ngoài, không có ngoại lệ. Lời xác nhận được ghi nguyên văn vào phiếu §5. `sourceKind=original` và `rightsBasis` (ngày 2026-12-07) được áp cho cả tám thành phần. So với blob đã đọc, packet chỉ đổi trạng thái, hai cột quyền, phiếu §5 và câu về điều kiện commit. Learner copy, giá trị pair và `referenceNote` giữ nguyên. Publisher EN/JA khác tác giả **chưa duyệt**. Không tạo CMS revision, không publish.

**Đồng bộ.** #15 Draft, head `a3f2af0ce14adadcada15ab961e56869fc866f64`, 4/4 `success`; `git rev-parse origin/codex/018-e3-learning-ui` sau `git fetch` khớp. Nhánh 019 đang checkout ở worktree chính nên giữ nguyên tại `ad0389d`. Nhánh content mới `codex/020-e3-self-introduction-content` tạo từ `a3f2af0` trong worktree `.tools/e3-content`.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git diff ad0389d -- <ADR 0007, evals.md, handoff.md> > <scratchpad>/content-local.patch` | 0 | Patch của diff local, sha256 `ab8e4d26…eeab1`; worktree chính không bị đổi. |
| `git worktree add -b codex/020-e3-self-introduction-content .tools/e3-content a3f2af0` | 0 | `.tools/` nằm trong `.gitignore`. Trước đó `git ls-remote` không có `codex/020*`. |
| `git apply --3way <patch>` | 1 | ADR 0007 áp sạch. `evals.md` và `handoff.md` xung đột ở phần nối cuối file: mục “UI xếp lại trên POST strict” của head UI và các mục content local. Giải bằng cách giữ cả hai, mục UI trước. |
| So sánh các dòng `+`/`-` của `git diff a3f2af0` với patch (sắp xếp, `diff`) | 0 | Trùng hoàn toàn: không mất hay thêm dòng khi giải xung đột. |
| Chép packet; cập nhật câu điều kiện commit trong packet và tiến độ T002 trong `tasks.md` | — | T002 vẫn mở vì Publisher chưa duyệt. |
| `node <scratchpad>/check-packet.mjs <worktree>` | 0 | Learner copy, pair và tám hàng provenance đã xác nhận; lời xác nhận nguyên văn, ngày, “Không có” ngoại lệ; không còn nhãn chờ; câu Publisher chưa duyệt và chưa tạo CMS revision có mặt; liên kết local; 0 secret finding. |
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs`, `node evals/check-compose-required-env.mjs` | xem bảng cuối mục | Gate tài liệu và credential gate trên file sẽ commit. |

Không đổi code nên không chạy backend, web hay browser test. CI chỉ chạy khi có `pull_request`, nên SHA content cần PR Draft để có CI. Publisher độc lập, screen reader thực, reviewer kỹ thuật độc lập, thử với 3–5 người học, bước Notice và ADR 0007 vẫn mở.

| Gate cuối lượt (trước commit) | Exit | Kết quả |
|---|---:|---|
| `git diff --cached --check` | 0 | Không lỗi whitespace trên năm file sẽ commit. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5 pass. |
| `node evals/check-repo-secrets.mjs` | 0 | Credential gate đạt cho file tracked, gồm packet đã stage. |
| `node evals/check-compose-required-env.mjs` | 0 | Compose yêu cầu `JALISH_OUTBOX_KEY`; không đổi Compose. |
| `git hash-object workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md` | 0 | Blob packet commit: `e87ff0a51d19b3bed59ec87992ccf17ebde33d03`. |

## CI của PR Draft content #16 — 07/12/2026

[PR #16](https://github.com/nguyendingluong20225878/JaLish/pull/16) Draft, open, chưa merge. Head `codex/020-e3-self-introduction-content` `05c33364a4408c62402991df9a94a0cb55383130`; base `codex/018-e3-learning-ui` `a3f2af0ce14adadcada15ab961e56869fc866f64` (head #15). #14 `ce474de` và #15 `a3f2af0` vẫn Draft.

| PR | Head | Run | `credential-gate` | `backend` | `frontend` | `compose-smoke` |
|---|---|---|---|---|---|---|
| [#16 Draft](https://github.com/nguyendingluong20225878/JaLish/pull/16) | `05c33364a4408c62402991df9a94a0cb55383130` | [47833244775](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47833244775) · attempt 1 · event `pull_request` · 4/4 | success · `146677340277` | success · `146677454533` | success · `146677454970` | success · `146677455849` |

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `curl` GitHub REST `pulls/16`, `pulls/14`, `pulls/15` | 0 | Draft, base/head như trên. |
| `curl` `actions/runs?head_sha=05c3336…`, `actions/runs/47833244775`, `…/jobs` | 0 | Một run `pull_request` gắn #16; bốn job báo đúng head `05c3336`, kết thúc 13:43 UTC. |

CI chỉ xác nhận gate kỹ thuật trên SHA đã ghi: credential gate, backend, frontend và Compose smoke. CI không duyệt nội dung, quyền, mức N5 hay accessibility. Commit ghi mục này tạo SHA mới và cần CI riêng, được ghi trong mô tả PR/handoff lượt sau. Content owner đã xác nhận quyền ở packet §5. Publisher EN/JA khác tác giả chưa duyệt. Không có CMS revision, không publish, không merge, không mời người học thử.

## Đề xuất AI review độc lập thay Publisher ở giai đoạn nội bộ — 07/12/2026

Chủ dự án chưa có Publisher người thật. Chủ dự án đã cân nhắc ba hướng: dùng AI duyệt, bỏ gate, hoặc tạo hồ sơ duyệt giả. Hướng tạo hồ sơ giả bị loại. Chủ dự án đồng ý soạn [ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md) ở trạng thái **Proposed**: ở giai đoạn nội bộ, AI review độc lập cộng chữ ký Content owner thay gate duyệt nội dung để merge tài liệu và nhập DB thử. Publisher người thật vẫn bắt buộc trước learner thật. [Prompt AI review](ai-review-prompt.md) yêu cầu chạy trong phiên mới, ưu tiên model khác, tự đánh giá learner copy và pair trước khi đọc lý do biên tập, và trả kết quả theo định dạng cố định. ADR 0006 chưa đổi.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git cat-file -p 8bf3756:<packet> \| git hash-object --stdin` | 0 | Blob `e87ff0a51d19b3bed59ec87992ccf17ebde33d03`, khớp blob ghi trong prompt. |
| `curl -s -o /dev/null -w "%{http_code}" <raw packet tại 8bf3756>` | 0 | HTTP 200; link trong prompt mở được. |
| Kiểm liên kết tương đối trong ADR 0008, prompt và ADR README | 0 | Mọi file đích tồn tại. |
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, credential gate. |

Chưa chạy AI review. Phiên agent này đã soạn nháp packet, nên không phải người duyệt độc lập theo ADR 0008. ADR 0008 chưa Accepted; Publisher, screen reader thực, reviewer kỹ thuật và ADR 0007 vẫn mở. Không tạo CMS revision, không publish, không merge.

## ADR 0008 Accepted — 07/12/2026

Chủ dự án `nguyendingluong20225878` chấp thuận [ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md) trong phiên làm việc với agent. ADR 0008 chuyển sang Accepted. ADR 0006 thêm chú thích bổ sung gate, phần còn lại giữ nguyên. Chỉ mục ADR và [prompt](ai-review-prompt.md) được cập nhật theo. Chưa chạy AI review, nên gate duyệt nội dung của packet N5 vẫn mở. Publisher người thật vẫn bắt buộc trước learner thật. Screen reader thực, T003 và ADR 0007 không đổi.

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, credential gate. |

## AI review lần 1 và xác nhận lại pair — 07/12/2026

[AI review](ai-review-2026-12-07-e87ff0a.md) chạy theo [ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md) trên blob `e87ff0a` (commit `8bf3756`): Pair **Cần sửa**, Unit/MCQ **Cần sửa**; không có lỗi nghĩa. Giới hạn độc lập: đã yêu cầu Fable 5.2 nhưng agent tự báo **Claude Opus 5.5**, trùng model soạn nháp. Agent thấy thông tin môi trường của phiên, không thấy lịch sử soạn nháp. Không mở nguồn tham khảo hay code.

Quyết định của Content owner: đổi `contextJapanese` thành `はじめて会った人に、名前を言うとき。`; đổi usage note thành “Use your name without さん. … 私は is often left out.”; giữ feedback; giữ bộ option và chấp nhận giới hạn gợi ý đáp án. Agent bổ sung giới hạn, Irodori L3-1 vào `referenceNote` của pair, và `sourceVersion` = `packet-blob:6e4463a…`. Content owner xác nhận lại quyền cho hai trường đã sửa trên blob `6e4463a7f7dcc3482b0a542201eeafb50babf695`, không có ngoại lệ (packet §5).

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git cat-file -p e87ff0a… > <scratchpad>/ai-review-input/packet.md`, `git hash-object` | 0 | Đầu vào review đúng blob `e87ff0a`. |
| Dựng lại blob `2ecd3ca` từ bản sao tạm và `git hash-object` | 0 | Hash khớp `2ecd3ca705b6a76f7405b9de6523febaf3254525`; `git diff --no-index` với `e87ff0a` chỉ đổi trạng thái, hai cột quyền của 8 hàng provenance và phiếu (kiểm từng hàng bằng script). |
| `git diff --no-index <bản 6e4463a> <packet>` | 1 (có khác biệt, đúng kỳ vọng) | Sau khi ghi xác nhận lại, chỉ đổi trạng thái quyền của pair, `sourceVersion` và phiếu. |
| `node <scratchpad>/check-packet.mjs <worktree>` | 0 | Learner copy và option không đổi; `contextJapanese` mới không còn 初/対/相/伝/場; usage note mới; 7 hàng unit giữ xác nhận lần 1; pair đã xác nhận lại, `referenceNote` có L3-1; `sourceVersion` cụ thể; không còn nhãn chờ; liên kết; 0 secret finding. |
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, credential gate. |
| `git hash-object <packet>` | 0 | Blob commit: `b7c26cc8c0c81be8538dfa0888aaa40d323ed3e3`. |

Còn mở: AI review lại trên SHA mới (ADR 0008), Content owner ký kết luận, Publisher người thật trước learner thật, screen reader thực, T003, ADR 0007. Không tạo CMS revision, không publish, không merge.

## AI review lần 2 và xác nhận lại pair lần 3 — 07/12/2026

[AI review lần 2](ai-review-2026-12-07-b7c26cc.md) chạy trên blob `b7c26cc` (commit `78c7426`) trong phiên agent riêng; agent tự báo **Sonnet 5.5**, khác model soạn nháp nhưng cùng nhà cung cấp. Kết quả: Pair **Cần sửa** (A7: `contextJapanese` dùng た-form và thể thông thường + とき, vượt mức N5), Unit/MCQ **Cần sửa nhẹ** (giới hạn gợi ý đáp án đã được chấp nhận; thêm điểm “politely” và tên Mina cố định).

Quyết định của Content owner (theo đề xuất của agent): `contextJapanese` → `はじめての人に、名前を言います。` (chỉ thể ます, bỏ khung câu Irodori L3-1); `englishDefinition` → “Used to tell someone your own name, …”; nhãn Notice “You ask whether the other person is Ken.” và thêm dòng “You don't add さん to your own name.”; tiêu đề packet ghi “N5 đề xuất”; bổ sung hai giới hạn. Giữ feedback và bộ option. Content owner trả lời câu hỏi xác nhận lại lần 3 trên blob `a27d353273920aea5da58b736586cf712c83d47b` bằng “tôi chốt, bạn hoàn thành giúp tôi”, không nêu ngoại lệ. Câu trả lời ngắn, không nhắc lại từng ý; agent ghi nguyên văn kèm câu hỏi ở packet §5 để Publisher tự đánh giá.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `git hash-object <packet>` trước khi ghi xác nhận | 0 | `a27d353273920aea5da58b736586cf712c83d47b`, blob đã đưa cho Content owner. |
| Script thay chuỗi có `assert count == 1` cho từng chỗ | 0 | Sau xác nhận chỉ đổi đoạn trạng thái, `sourceKind`/`sourceVersion`/căn cứ quyền của pair, hàng provenance pair và phiếu lần 3. |
| `node <scratchpad>/check-packet.mjs <worktree>` | 0 | `contextJapanese` thể ます, không còn 会った/とき/初/対/相/伝/場; `englishDefinition` mới; Notice có dòng さん; 7 hàng unit giữ xác nhận lần 1; pair xác nhận lần 3; `sourceVersion` = `packet-blob:a27d353…`; không còn nhãn chờ; 0 secret finding. |
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, credential gate. |

Còn mở: AI review lần 3 trên SHA mới (ADR 0008, có thể giới hạn ở các trường vừa đổi), Content owner ký kết luận, Publisher người thật trước learner thật, screen reader thực, T003, ADR 0007. Không tạo CMS revision, không publish, không merge.

## AI review lần 3 và CI của `600aa1e` — 07/12/2026

[Run 47860667790](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47860667790) trên head `600aa1e` của #16: credential-gate, backend, frontend, compose-smoke đều success.

[AI review lần 3](ai-review-2026-12-07-e6312e8.md) chạy trên blob `e6312e8` (commit `600aa1e`) trong phiên agent riêng; agent tự báo **Haiku 5.5** và tự kiểm blob khớp. Không còn lỗi nội dung mới: A5–A8 đạt, A7 (mức N5) đạt. A3 vẫn Không đạt (gợi ý đáp án, đã được chấp nhận). Content owner giao agent chọn cách xử lý; các mục Cần người quyết được giữ kèm lý do. B4b: câu xác nhận lần 3 chưa nêu rõ phạm vi. Content owner đề nghị agent xác nhận thay; agent từ chối. Packet ghi quyền lần 3 của pair là **chờ câu xác nhận nêu rõ phạm vi**.

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `git cat-file -p e6312e8… > <scratchpad>/ai-review-input-3/packet.md`, `git hash-object` | 0 | Đầu vào review đúng blob `e6312e8`. |
| `node <scratchpad>/check-packet.mjs <worktree>` | 0 | Trạng thái quyền lần 3 của pair ghi chờ ở cả ba chỗ; nội dung learner copy và pair không đổi. |
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, credential gate. |

Chưa ký kết luận theo ADR 0008 vì còn B4b. Không nhập DB thử, không tạo CMS revision, không publish, không merge.

## Xác nhận lần 3 nêu rõ phạm vi — 07/12/2026

[Run 47863221302](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47863221302) trên `ea5ab85`: 4/4 success. Content owner gửi hai câu bổ sung, cùng phủ mọi ý của câu hỏi lần 3 (đọc hai trường trên blob `a27d353`; quyền sử dụng, sửa, phân phối; không nhập văn bản/asset từ nguồn ngoài; giữ `nguyendingluong20225878`, `JALISH-ORIGINAL`; không có ngoại lệ). Agent ghi nguyên văn ở packet §5, chuyển quyền của pair sang đã xác nhận (lần 1–3) và đóng mục B4b của AI review lần 3. Nội dung learner copy và pair không đổi.

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `node <scratchpad>/check-packet.mjs <worktree>` | 0 | Pair xác nhận lần 1–3; phiếu §5 có nguyên văn câu (1)–(3); không còn nhãn chờ. |
| `git diff --cached --check`, `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, 5/5 test, credential gate. |

Còn mở: Content owner ký kết luận theo mẫu ADR 0008; Publisher người thật trước learner thật; screen reader thực; T003; ADR 0007. Không tạo CMS revision, không publish, không merge.

## Content owner ký kết luận AI review (ADR 0008) — 07/12/2026

[Run 47864476736](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47864476736) trên `203e2e9`: 4/4 success. Content owner gửi chữ ký kết luận theo mẫu trong [prompt](ai-review-prompt.md), trong phiên làm việc với agent. Nguyên văn:

```text
AI review: lần 1 ai-review-2026-12-07-e87ff0a.md, lần 2 ai-review-2026-12-07-b7c26cc.md, lần 3 ai-review-2026-12-07-e6312e8.md (PR #16)
Đã xử lý từng mục Không đạt/Cần người quyết: theo bảng "Xử lý" trong từng file review. Đã sửa contextJapanese, usageNoteEnglish, englishDefinition và Notice. Giữ bộ option và feedback, chấp nhận giới hạn gợi ý đáp án (A3).
SHA sau xử lý: 203e2e955e0f3f94a5c2c9b569e29ff3e764ae30 (packet blob 5825a34d2585e6132c85353b58432728270e74aa)
Xác nhận lại quyền cho thành phần đã sửa: có, lần 2 và lần 3 trong packet §5
Content owner: nguyendingluong20225878 — ngày: 07/12/2026
Ghi chú: AI review không thay Publisher người thật trước khi mời learner thật.
```

Kết quả: gate duyệt nội dung **giai đoạn nội bộ** theo ADR 0008 đạt cho packet blob `5825a34`. Gate này chỉ cho phép merge tài liệu nội dung và nhập DB thử bằng tài khoản thử có gắn nhãn; không mời learner thật, không publish ở môi trường có learner thật. Mọi sửa nội dung sau blob `5825a34` cần xác nhận quyền lại và AI review mới. Giới hạn độc lập: ba lần review đều do agent Anthropic (Opus 5.5, Sonnet 5.5, Haiku 5.5) trong phiên riêng; chưa có review từ nhà cung cấp khác. Chữ ký chưa được đăng thành comment trên PR #16 vì máy không có `gh`; bản ghi này là nguồn chính.

Còn mở: Publisher người thật trước learner thật; screen reader thực; T003; ADR 0007; bước Notice hoặc unit học trước; thử với 3–5 learner. Chưa merge, chưa nhập DB thử, chưa tạo CMS revision, chưa publish.

## Chạy thử packet N5 qua CMS, learner GET và attempt trên PostgreSQL — 07/12/2026

[`SelfIntroductionPacketPostgresTest`](../../backend/src/test/java/app/jalish/SelfIntroductionPacketPostgresTest.java) đọc giá trị trực tiếp từ bảng §1, §3, §4 của packet (không chép tay), rồi chạy qua guard thật trên database PostgreSQL riêng của test: pair draft → in_review → approved → published; unit create → submit → approve → publish; learner GET; ba attempt A, B, C. Tài khoản editor/publisher là tài khoản thử của test, chỉ tồn tại trong DB tạm, **không phải bằng chứng Publisher** (ADR 0008). Không có DB thử lâu dài, không seed, không bật publish ngoài test.

Kiểm được:
- CMS nhận đủ dữ liệu packet: `partOfSpeech` `expression` (cột text tự do, V3), `sourceKind` `original`, provenance 7 thành phần, độ dài trong giới hạn V7, nháy cong “ ” trong explanation lưu và trả nguyên văn.
- `GET /api/v1/pairs/{id}` trả display và `contextJapanese`, không chứa `[name]`.
- Learner GET: title, objective, prompt và ba option đúng thứ tự A, B, C như packet; 6 attribution (title, objective, prompt, ba option) đều là `JaLish`; không có explanation, `correct`/`isCorrect`, `authorName`, `rightsBasis`, `licenseCode` hay `referenceNote`.
- ACK: chỉ B đúng; `correctOptionId` là B; `explanationEn` trùng nguyên văn packet ở cả ba lần; progress version 1 → 3.

| Lệnh | Exit | Kết quả và giới hạn |
|---|---:|---|
| `mvn -B -o test -Dtest=SelfIntroductionPacketPostgresTest` (Maven 3.9.9 local, PostgreSQL nhúng zonky; Docker không chạy trên máy) | 0 | 1 test, 0 lỗi. CI chạy lại trên service PostgreSQL 17. |

Chưa kiểm: UI thật với dữ liệu này, screen reader, và việc `explanationEn` hiển thị tiếng Nhật thiếu `lang="ja"` (sửa thuộc nhánh UI #15; chưa làm vì worktree #15 được giữ nguyên).

## ADR 0009 Accepted, sửa `lang="ja"` và AI technical review T003 — 08/12/2026

Chủ dự án chấp thuận ADR 0009, cho phép sửa nhánh UI #15 và đồng ý tự kiểm Narrator. Các bước:
1. #15 `31dd703`: `MixedLanguageText` bọc tiếng Nhật trong `explanationEn` bằng `lang="ja"`. [Run 47874327194](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47874327194) 4/4.
2. [AI technical review](ai-tech-review-2026-12-08-ce474de-31dd703.md) (Sonnet 5.5) trên #14 `ce474de` + #15 `31dd703`: #14 Cần sửa nhẹ (T5 cần người quyết, T4 khoảng trống test), #15 Cần sửa (T8).
3. #15 `ff6a7e5`: bọc title/objective/prompt/credits; test POST 400/404/401/403. [Run 47875144286](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47875144286) 4/4. Review lại: còn sót `日本語` trong alert.
4. #15 `3af69fd`: sửa alert, test prompt tiếng Nhật ở mọi view, regex escape tường minh + kanji mặt phẳng bổ sung. Review lại lần 2: **T8 Đạt**.
5. T5 giữ 404: trigger V7 chặn mọi UPDATE trên revision `published`, nên nhánh này chỉ gặp revision chưa từng published.

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `npm test` (apps/web, worktree #15) | 0 | 38/38 (trước đó 28/28). |
| `npx tsc -b` | 0 | Typecheck; không chạy `vite build` để giữ nguyên `apps/web/dist/` chưa theo dõi. |
| `git diff --cached --check`, `node evals/check-repo-secrets.mjs` | 0 mỗi lệnh | Whitespace, credential gate. |

Giới hạn: review AI cùng nhà cung cấp (Anthropic) với model viết code; chỉ đọc tĩnh, không chạy test. Test UI dùng mock; tích hợp backend dựa vào test PostgreSQL. Screen reader thực chưa kiểm. Chưa merge.

## Dựng stack học thử nội bộ và nhập packet N5 — 09/12/2026

Theo yêu cầu của chủ dự án, agent dựng stack Compose riêng `jalish-trial` từ worktree #16 (gồm code #14, #15, #16), với [`compose.learning-trial.yaml`](../../infra/compose.learning-trial.yaml) và một override cổng tạm (web `localhost:5174`, Mailpit `localhost:8026`) để không đụng stack demo `infra` đang chạy ở 5173/8025. DB thử nằm trong volume riêng của project `jalish-trial`.

- Ba tài khoản thử `trial-editor`/`trial-publisher`/`trial-learner@example.invalid`, đăng ký và xác minh qua Mailpit; mật khẩu ngẫu nhiên chỉ lưu ngoài repo. Role editor/publisher gán bằng SQL **chỉ trong DB thử**. Learner lưu hồ sơ en → ja.
- [`import-packet-trial.ps1`](trial/import-packet-trial.ps1) chạy với `-AssumeReviewed`: agent thao tác thay cho người duyệt thử, rồi đối chiếu màn review đã in với packet (display, context, definition, example, ba option, đúng một option đúng, explanation, 7 attribution `JaLish`, `JALISH-ORIGINAL`, `sourceVersion`). **Không phải bằng chứng Publisher** (ADR 0008 mục 4).
- DB thử: pair, unit, activity đều `published`, `created_by <> reviewed_by`. Option A/B/C và explanation khớp nguyên văn packet.
- Learner GET (tài khoản learner thử): title, prompt đúng; 6 attribution `JaLish`; progress `not_started` v0; không chứa explanation, `isCorrect`, `"correct"`, `rightsBasis`, `referenceNote`, mã quyền hay tên tác giả.

Lỗi tìm thấy và đã sửa trong script: API xóa cookie `XSRF-TOKEN` sau một số response; script nay lấy CSRF mới trước mỗi request ghi như web client. Ghi chú vận hành: chạy thử nhiều lần chạm giới hạn đăng nhập 15 phút (`RATE_LIMITED`); agent xóa `auth_rate_buckets` **chỉ trong DB thử**.

Chưa làm: học thử trên UI và Narrator (chủ dự án tự làm), dọn stack (`docker compose -p jalish-trial -f infra/compose.yaml down -v`).

## Test đồng thời cho POST attempt (khoảng trống T4 của AI tech review) — 14/12/2026

Thêm bốn test trong `LearningAttemptPostgresTest`, không sửa code sản phẩm:
- `concurrentFirstAttemptRetryAtVersionZeroCommitsOnce`: hai request cùng `attemptId`, cùng payload, learner chưa có progress. Hai request bị chặn cùng lúc trên placeholder version 0 (transaction giữ chỗ rồi rollback). Kết quả: cả hai 200 với body giống nhau, 1 attempt, version 1.
- `concurrentReuseOfOneAttemptIdWithDifferentPayloadCommitsOnce`: cùng `attemptId`, khác đáp án. Kết quả: một 200, một 409 `IDEMPOTENCY_KEY_REUSED`, 1 attempt; đáp án lưu là của bên thắng, chỉ payload bên thắng replay được.
- `archiveWaitingBehindAnInFlightAttemptLetsItCommitFirst`: archive chờ khóa `FOR SHARE` của attempt đang chạy. Attempt commit 200 trước, archive sau; attempt mới sau đó 410, không ghi.
- `attemptWaitingBehindAnInFlightArchiveIsRetiredWithoutWriting`: attempt chờ archive chưa commit. Sau khi archive commit, attempt nhận 410 `CONTENT_RETIRED`, không ghi attempt/answer/progress.

Đồng bộ bằng `pg_stat_activity` (`wait_event_type='Lock'`) để chắc các phiên thật sự tranh khóa trước khi thả.

`mvn -B -o test -Dtest=LearningAttemptPostgresTest`: exit 0, 15/15. Full `mvn -B -o test`: exit 0, 43/43 (embedded PostgreSQL). Giới hạn: chưa đổi current revision đồng thời (chỉ archive unit); chưa chạy lặp nhiều lần để dò flaky; CI chờ PR của nhánh `codex/021-auto-night`.

## Siết kiểu JSON ở POST attempt (AI tech review T3) — 14/12/2026

Lỗi thật trước khi sửa: Jackson ép `"baseVersion":"0"` thành `0`, nên request được ghi và trả 200. Đã xác nhận bằng cách chạy test mới trên controller cũ: exit 1, `expected 400 but was 200`.

Sửa riêng trong `LearningAttemptController`, không đổi cấu hình Jackson toàn cục:
- năm trường ID phải là chuỗi JSON;
- `baseVersion` phải là số nguyên JSON nằm trong khoảng `long`.

Sai một trong hai thì trả 400 `INVALID_ATTEMPT` trước khi ghi hoặc replay. Chuỗi không phải UUID vẫn trả `INVALID_JSON` như trước. Request hợp lệ không đổi hành vi. Đã cập nhật mô tả 400 trong OpenAPI và [spec](spec.md). Client DTO không đổi vì đã gửi đúng kiểu.

Test `coercibleJsonTypesAreRejectedBeforeWritingOrReplaying` kiểm các trường hợp sau:
- `baseVersion` là `"0"`, `0.9`, `0.0`, `true`, `"1e0"`, `null`, hoặc số vượt `long`;
- trường ID là số, boolean, mảng hoặc object;
- replay bị chặn với bản ép kiểu của payload đã commit.

`mvn -B -o test`: exit 0, 44/44. CI chờ PR của nhánh `codex/021-auto-night`.

## Kiểm tự động phần đọc packet của script nhập học thử — 15/12/2026

Thêm `evals/check-packet-parse.mjs` và một bước mới trong job `credential-gate` (các bước khác giữ nguyên). Bước này chạy `import-packet-trial.ps1 -ParseOnly`, rồi so kết quả với một bộ đọc độc lập viết theo đúng logic của `SelfIntroductionPacketPostgresTest`:
- 18 trường pair;
- ba option theo thứ tự A/B/C, B đúng, kèm provenance;
- explanation;
- `sourceVersion`.

Bước này cũng kiểm các bất biến mà dry run PostgreSQL kiểm (author, attribution, license, lemma, từ loại, `sourceKind`). Bước không gọi API, không cần Docker và không đọc secret.

- Local: `node evals/check-packet-parse.mjs` exit 0, "Packet parse check passed: pair (18 fields), 3 options, explanation and packet-blob:a27d353… match".
- Mutation check trên bản sửa tạm của script (đã khôi phục, `git status` sạch):
  - đổi option đúng sang A: exit 1;
  - đọc `displayJapanese` từ hàng `displayEnglish`: exit 1.
- Giới hạn:
  - Hai bộ đọc chỉ được chứng minh là khớp nhau; đúng sai của nội dung packet không được chứng minh.
  - Phần gọi API của script (CSRF, thứ tự duyệt) vẫn chỉ được kiểm bằng lần chạy thật ngày 09/12/2026.
  - Script đòi `-EditorEmail`/`-PublisherEmail` cả khi `-ParseOnly`, nên bước CI truyền địa chỉ `example.invalid` không dùng tới.
  - CI chờ PR của nhánh `codex/021-auto-night`.
