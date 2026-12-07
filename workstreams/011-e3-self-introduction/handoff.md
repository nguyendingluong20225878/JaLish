# Handoff — E3

## POST strict request — 07/12/2026

[PR #14](https://github.com/nguyendingluong20225878/JaLish/pull/14) triển khai quyết định đã chốt: trường ngoài sáu trường, kể cả `userId`, trả `400 INVALID_ATTEMPT` trước khi ghi hoặc replay. Auth principal xác định chủ attempt. OpenAPI đóng schema request và DTO web đã khớp. Full local backend 38/38 trên PostgreSQL nhúng. [Chi tiết kiểm](evals.md#post-attempt-từ-chối-trường-lạ--07122026)

ADR 0007 vẫn Proposed. Chủ dự án ưu tiên hướng B khi đủ điều kiện. Phạm vi PR này là validation và contract POST. Review kỹ thuật, Publisher khác tác giả và các gate học thử còn mở.

Branch `codex/014-e3-self-introduction-plan`, [PR #11 draft](https://github.com/nguyendingluong20225878/JaLish/pull/11) xếp trên PR #10. PR này chỉ chuẩn bị prototype/contract; chưa có API/schema/activity E3 hoặc học liệu published. Chủ dự án đã chốt 1A/2A/3A và cho phép code thử trong PR draft; gate Publisher khác tác giả và Auth/kiến trúc reviewer độc lập chuyển sang **trước merge hoặc mời learner học thử**, chưa đạt. Xem `evals.md` cho lệnh và giới hạn.

Đã tạo prototype dev-only bấm được, kiểm AX/keyboard và screenshot ở 320/768/1280; đã sửa ví dụ làm lộ đáp án và khóa state lab khi submit chưa xác nhận. Build/tests web đạt. Docker daemon trước đây không có nên không có Auth/PG E2E local; zoom 200%, screen reader thật và kiểm người học vẫn mở. PR code đầu tiên được mở draft với PostgreSQL test; xem `plan.md`.

## Bổ sung 05/12/2026

Rà lại PR #11: prototype giờ hiển thị riêng `submitting`, ACK/mất ACK giả lập; retry giữ một attempt ID/đáp án, lượt mới xóa lựa chọn và tạo ID mới. Offline trước submit giữ lựa chọn. Thêm error state và copy nêu rõ mọi màn đều mô phỏng, không có Auth/content published. Ảnh mới và lệnh/exit trong `evals.md`. `npm test` 13/13, build và diff check exit 0; Docker vẫn exit 1. Không đánh dấu T001 Done vì chưa có UI reviewer, zoom 200%, screen reader hoặc thử với người học.

Ở lần rà prototype trước, ADR 0006 còn Proposed. Chủ dự án nay đã chốt 1A/2A/3A; xem mục bàn giao mới bên dưới. Chưa viết migration/API/activity trong PR này. PR #11 giữ draft.

CI của code commit `23c400e`: [run 47474591433](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47474591433) xanh 4/4. Head trước lượt cập nhật ADR là `26f9b30`: [run 47474855634](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47474855634) xanh 4/4; cả hai không xác nhận working tree tài liệu mới.

## Quyết định chủ dự án 05/12/2026 và việc chờ

- ADR 0006 đã nhận 1A: mở rộng Content CMS; Publisher duyệt Anh–Nhật khác tác giả revision, gồm unit/activity, đáp án, distractor, giải thích, provenance. Content owner là vai trò **Lead biên tập JA←EN**; chưa ghi cá nhân. Học liệu đầu tiên chỉ tự soạn có hồ sơ quyền; nguồn ngoài duyệt từng asset, thiếu bằng chứng/người duyệt thì draft.
- 2A: attempt practice mới commit tăng progress.version một lần; UI báo lưu sau ACK, retry cùng ID/payload không tăng thêm; không suy ra unit complete/mastery. 3A: attempt mới trên revision thu hồi trả 410 không ghi; attempt đã commit giữ audit/replay cho đúng learner.
- [Checklist reviewer](review-checklist.md) chưa có bằng chứng Content owner hoặc Auth/kiến trúc. Bước nhỏ kế tiếp: hai reviewer xác nhận hồ sơ/contract trước code; sau đó mở PR Content CMS một unit/một MCQ như `plan.md`. PR #11 giữ draft, không seed fixture thành published và không tự triển khai API/schema/activity E3.

## Điều chỉnh gate của chủ dự án 05/12/2026

Chủ dự án làm Content owner và lập trình viên cho N5 đầu. Được triển khai API/schema trong PR **draft riêng** với fixture test và PostgreSQL thật trước review độc lập. Publisher khác tác giả duyệt học liệu và reviewer kỹ thuật độc lập kiểm Auth/ownership, idempotency, `baseVersion`, race, rollback **trước merge hoặc mời người dùng đăng nhập học thử**; chưa có bằng chứng hai review. Tài liệu lịch sử phía trên phản ánh gate cũ ở thời điểm đó.

Ba repo [tham khảo](../../docs/research/reference-repos-audit.md) chỉ cho luồng/cấu trúc, không nhập học liệu/asset. Unit đầu JA←EN tự biên soạn, ghi tác giả, nguồn tham khảo và quyền từng thành phần; fixture test không trở thành published. Bước tiếp: PR Content CMS một unit/một MCQ revision với migration/OpenAPI/client DTO/PostgreSQL tests, chưa có learner attempt. Hoàn thiện N5 qua gate nội dung rồi lần lượt N4 → N3 → N2, biên soạn/duyệt riêng từng level.

## Triển khai thử trên branch riêng 05/12/2026

PR #11 head `28244e9` vẫn draft, [CI 47478737800](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47478737800) 4/4. [PR #12 draft](https://github.com/nguyendingluong20225878/JaLish/pull/12) trên branch `codex/015-e3-content-cms` xếp trên head đó: V7 additive, CMS một unit/một MCQ revision, provenance từng thành phần, kiểm Editor/Publisher khác tác giả, pair published, draft isolation và published immutability. Có OpenAPI sinh từ controller và DTO web. `JALISH_LEARNING_LOCAL_PUBLISH_ENABLED` mặc định false; fixture chỉ ở test PostgreSQL, không seed hoặc learner GET/attempt/progress.

Local targeted PostgreSQL sau guard cuối 3/3, full backend 26/26 trước guard refinement cuối; `npm test` 13/13 và `tsc --noEmit` đạt. Secret scan staged và 38 link docs đạt. Xem `evals.md` cho lệnh/giới hạn. Chờ CI của SHA mới, PR draft và review độc lập. Bước code kế tiếp sau Content CMS là learner GET gắn Auth/profile rồi attempt/progress theo 2A/3A trong PR riêng; không tự bắt đầu học thử.


## Learner GET trên branch riêng — 06/12/2026

Branch `codex/016-e3-learner-get`, [PR #13 draft](https://github.com/nguyendingluong20225878/JaLish/pull/13) xếp trên PR #12 head `1c871a5`. Code commit trung gian `f7c3cd0786b070d06437954b47ebfce0ba05443b` có [CI run 47548353574](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47548353574); head cuối sau trigger rollback cần kiểm CI riêng. Thêm V8 logical activity identity, backfill V7 và tương thích INSERT cũ của PR #12, learner GET chỉ đọc published unit Self-introduction, Auth principal + profile đã lưu `en → ja`, response trước submit chỉ prompt/options và attribution công khai, progress khởi tạo `not_started/0/persisted:false`. OpenAPI, DTO web và test PostgreSQL đi cùng. Local publish mặc định khóa, không seed nội dung thật; không có POST attempt/progress hoặc UI kết nối. Test fixture published không phải học liệu đã qua Publisher review.

Full backend sau trigger rollback: `mvn -q test` exit 0, 27/27; `npm test` exit 0, 13/13; `npx tsc --noEmit -p tsconfig.json` exit 0. V8 upgrade có dữ liệu V7, code INSERT cũ và các case Auth/profile/published/archive/error/response schema trong PostgreSQL thật đã kiểm. Xem `evals.md` để biết lỗi OpenAPI phát hiện và sửa. Secret gate staged exit 0; CI của head cuối phải kiểm riêng; chưa có review độc lập. `apps/web/dist/` và `artifacts/` untracked được giữ nguyên.

PR nhỏ kế tiếp: POST attempt/progress theo ADR 0006 2A/3A; xác định owner từ JWT, `attemptId` idempotent và payload binding, `baseVersion`, 410 khi revision thu hồi, replay của attempt đã commit, rollback/race PostgreSQL. Cập nhật GET để trả progress đã commit của đúng learner; client/UI chỉ kết nối sau contract và eval. Reviewer độc lập và Publisher khác tác giả vẫn là gate trước merge hoặc học thử.


## POST attempt/progress trên branch riêng — 06/12/2026

Branch `codex/017-e3-attempt-progress` xếp trên PR #13 head `8a83279`. Thêm V9 (`learning_progress`, `learning_attempts`, `learning_attempt_answers`, trigger snapshot bất biến), `POST /api/v1/learning/activities/{activityId}/attempts` theo ADR 0006 2A/3A, GET đọc progress đã commit của principal, DTO web và `LearningAttemptPostgresTest`. Chi tiết contract và các điểm **(cần review)** ở mục mới trong `spec.md`; bằng chứng và giới hạn ở `evals.md`.

Kết quả local: `mvn -q test` exit 0, 35/35; mutation bỏ khóa làm hai test race fail như mong đợi; `npm test` 13/13, `tsc` và build ra thư mục tạm exit 0; secret gate, compose-env check và diff check exit 0. Không chạy Compose smoke/migration restart local vì stack demo của người dùng đang chạy trên volume riêng. Máy không có `gh` nên PR draft cần được mở trên GitHub; CI chỉ chạy khi có PR.

Cần reviewer kỹ thuật độc lập quyết định/xác nhận: (1) cách hiểu "thu hồi" = không còn current published, unit/pair archive hoặc pair revision hết published → 410, còn draft/ID lệch → 404; (2) trường `userId` lạ trong body bị bỏ qua thay vì 400; (3) 409 không kèm version hiện tại, client đọc lại GET; (4) attempt giữ vô thời hạn, chưa có chính sách xóa. Bước kế tiếp sau review: PR web nối Account → unit → activity với `attemptId` bền qua reload và browser E2E. Không merge, deploy, mở publish thật hay mời học thử; Publisher và reviewer kỹ thuật độc lập vẫn là gate.


## Rà contract POST — 06/12/2026 (lượt 2)

Head trước lượt: `4333cb1`, chưa có PR, nên chưa có CI. Lượt này thêm test PostgreSQL cho superseded revision 2 và lỗi lúc COMMIT, kiểm GET sau 409, ghi bảng superseded/archived/ID không khớp, đường phục hồi client, lựa chọn trường `userId` và [ADR 0007 Proposed](../../docs/adr/0007-learning-history-retention.md) về lưu giữ/xóa learning history. Không có lỗi code nào được xác nhận nên không sửa code chính. Full backend 37/37, web 13/13 và tsc đạt (xem `evals.md`).

**Chủ dự án cần chốt:**
1. Trường lạ trong POST: bỏ qua (A) hay `400` (B, đề xuất).
2. ADR 0007: thị trường/luật áp dụng, thời hạn giữ, ẩn danh hay xóa cứng.

**Reviewer kỹ thuật độc lập cần xác nhận:** bảng thu hồi 410/404; thứ tự replay trước flag/410/version; khóa progress và unique `result_version`; lỗi COMMIT thành 503 rồi retry cùng ID; ownership A/B. Bằng chứng nằm trong `LearningAttemptPostgresTest`.

**Phạm vi PR UI kế tiếp (sau khi PR này có CI và review):** nối Account → unit → activity MCQ → submitting → result trên web thật.
- Lưu `attemptId` cùng đáp án đã nộp bền qua reload, đến khi nhận ACK hoặc bị bỏ.
- Chỉ báo "đã lưu" sau 200.
- `503`/mất mạng: retry cùng ID.
- `409`/`410`: GET lại rồi cho trả lời lại với ID mới.
- Hiện `in_progress` mà không gọi là hoàn thành.
- Browser E2E với Auth thật, ảnh 320/768/1280, a11y.

Không đưa FSRS, học liệu thật hay mở publish vào PR UI. Tất cả PR giữ draft; không merge, deploy hay mời học thử.


## UI học `/learn` — 06/12/2026

Branch `codex/018-e3-learning-ui` từ nhánh POST `8018296`. Nhánh POST **vẫn chưa có PR draft hoặc CI**; đây là gate mở, nên PR UI không kết luận tích hợp đạt. Đã thêm:
- `SelfIntroductionPractice` cho route `/learn`, link từ Account khi profile `en → ja`, nav "Learn";
- bản ghi retry trong sessionStorage gắn user, bị xóa khi sign-out/ACK/bỏ lượt/409/410;
- `learning.css` chỉ dùng token có sẵn;
- trang dev-only `learn-fixture.html`;
- 14 test component mới, và state inventory trong `spec.md`.

Đã sửa lỗi CSS radio bị đẩy lên một dòng ở 320 px và copy "You chose …。." thừa dấu chấm. Kết quả: web 27/27, tsc, build ra thư mục tạm, kiểm Chrome 34 ảnh và bàn phím, contract backend 18/18 (xem `evals.md`).

**Còn mở:**
1. Mở PR draft cho nhánh POST và nhánh UI, rồi ghi CI đúng SHA.
2. Auth/browser E2E thật trên môi trường thử riêng (không dùng volume Compose đang chạy), cần nội dung được Publisher duyệt hoặc fixture chỉ trong DB thử.
3. Kiểm screen reader thật, zoom chữ 200% thật, 3–5 người học.
4. Chủ dự án chốt ADR 0007 và cách xử lý trường lạ `userId`; chưa được duyệt.
5. Reviewer Publisher và kỹ thuật độc lập vẫn là gate trước merge hoặc học thử.

Không merge, deploy, mở publish hay mời học thử.

## Browser E2E cô lập và sửa retry khi unit bị thu hồi — 07/12/2026

Tiếp tục `codex/018-e3-learning-ui` tại `0f1e853f11f19fae450c41056502c751d2f71e2f`, xếp trên POST `80182969a10e38da3b7c52ef8f2e354c40438979`. Remote của POST và UI đúng quan hệ với learner GET #13. GitHub REST trả 0 PR và 0 workflow/check run cho từng head. **Gate PR/CI vẫn mở.** Diff UI và tài liệu chỉ nằm ở worktree local của nhánh UI.

Chrome đã chạy register → email verify → login → profile `en → ja` → learner GET → POST → result/review với Spring, PostgreSQL 17.11 và SMTP cục bộ. Hai tài khoản Editor/Publisher tổng hợp riêng thao tác fixture qua CMS. Quyền chỉ gán trong DB thử. Một attempt mới tăng version và thêm một row attempt/answer. Mất ACK hoặc reload rồi retry đúng ID/payload giữ nguyên bộ ba. 409/410 yêu cầu “Reload the unit” để GET mới rồi bắt đầu với radio chưa chọn. Có bằng chứng trực tiếp cho 401/403/404, GET/POST 503 và rollback COMMIT.

Sửa `SelfIntroductionPractice` để xác thực và khôi phục lượt chờ của đúng user trước learner GET. Browser tái hiện lỗi cũ khi unit archive lúc ACK chưa đến. Sau sửa, retry nhận 200 từ snapshot đã commit và progress giữ `6/6/6`. Gắn `lang="ja"` cho tên ngôn ngữ đích trong màn học. Web 27/27, build, audit, service worker, backend 37/37 và các gate liên quan exit 0. [Evals](evals.md#chrome-auth-api-và-postgresql-cô-lập--07122026) có lệnh, exit code, ảnh 320/768/1280 CSS px, Chrome page zoom 200% và phạm vi đã kiểm qua fixture/backend.

Tiến trình thử đã dừng, xác minh không còn listener ở các cổng thử. Compose của người dùng, `apps/web/dist/` và `artifacts/` giữ nguyên. Thư mục tạm còn trên đĩa do chính sách thực thi chặn lệnh dọn đệ quy.

**Còn mở** gồm hai PR draft xếp tầng và CI của đúng SHA sau khi có PR, screen reader thực, usability 3–5 người, [ADR 0007](../../docs/adr/0007-learning-history-retention.md), quyết định trường lạ `userId`, Publisher học liệu thật và reviewer kỹ thuật độc lập.

## Bàn giao diff UI và hai PR draft — 07/12/2026

Diff UI giữ thứ tự Auth → khôi phục lượt chờ của đúng user → learner GET khi cần unit hiện tại. Hai test reload kiểm ACK, ID/payload và bản ghi của user khác. Web 28/28, backend 37/37 trên PostgreSQL nhúng, build, audit, service worker và các gate repo đạt với giới hạn ghi trong [evals](evals.md#rà-diff-trước-khi-push-ui--07122026). Chrome E2E dùng Auth, Spring và PostgreSQL thật. Học liệu và Publisher đều tổng hợp trong DB thử. Publisher học liệu và reviewer kỹ thuật độc lập vẫn cần ký review.

Tại lần kiểm trước push, hai nhánh chưa có PR hoặc run CI. Môi trường thiếu công cụ có quyền tạo draft PR. Mở POST trước rồi UI, chọn **Create draft pull request** ở mỗi trang so sánh.

### POST draft

Base `codex/016-e3-learner-get` · head `codex/017-e3-attempt-progress` (`80182969a10e38da3b7c52ef8f2e354c40438979`). [Mở compare POST](https://github.com/nguyendingluong20225878/JaLish/compare/codex/016-e3-learner-get...codex/017-e3-attempt-progress?expand=1)

**Tiêu đề** `feat(e3): add idempotent practice attempts and progress`

Thêm POST attempt cho một MCQ và migration V9 additive. Chủ attempt lấy từ Auth principal. Attempt mới kiểm `baseVersion` và ghi attempt, answer, progress trong một transaction. Retry đúng ID/payload replay kết quả đã commit, kể cả sau thu hồi. Attempt mới trên revision thu hồi trả 410. GET đọc progress đã commit của đúng learner và giữ đáp án ngoài response trước submit. OpenAPI và DTO đi cùng thay đổi. Backend 37/37 trên PostgreSQL nhúng, gồm ownership, race, version, replay và rollback kể cả lỗi lúc COMMIT. Khi rollback ứng dụng, giữ schema additive và lịch sử đã ghi. Chờ CI của PR, quyết định xử lý trường lạ `userId`, ADR 0007 và review kỹ thuật độc lập.

### UI draft

Base `codex/017-e3-attempt-progress` · head `codex/018-e3-learning-ui`. [Mở compare UI](https://github.com/nguyendingluong20225878/JaLish/compare/codex/017-e3-attempt-progress...codex/018-e3-learning-ui?expand=1)

**Tiêu đề** `feat(e3): connect learner practice and recover unconfirmed attempts`

Nối Account → `/learn` → MCQ → kết quả/review theo contract POST. Sau mất ACK và reload, Auth xác định user trước khi UI khôi phục bản ghi chờ, kể cả khi unit vừa thu hồi. Retry gửi đúng `attemptId` và payload. Đáp án, giải thích và trạng thái đã lưu chỉ hiện sau ACK. Chrome với Auth/Spring/PostgreSQL cô lập xác nhận retry sau archive trả 200 và bộ đếm giữ `6/6/6`. Test component (API mock) kiểm thứ tự khôi phục, chờ ACK và bản ghi của tài khoản khác. Web 28/28 và build đạt. Chờ CI của PR, screen reader thực, thử với 3–5 người học và review độc lập.

Khi cả hai PR đã mở, ghi URL, head SHA, run ID và kết luận theo từng job vào đây và `evals.md`. Giữ draft đến khi qua các gate. ADR 0007 và lựa chọn xử lý `userId` lạ cần chủ dự án quyết định. Thử với người học diễn ra sau các gate phát hành theo ADR 0006.

## Trạng thái trước khi mở PR — 07/12/2026

Hai URL nhận được vẫn là trang compare. `git ls-remote origin` exit 0 xác nhận POST ở `80182969a10e38da3b7c52ef8f2e354c40438979` và UI ở `dd43607658574588702bc2953d4a3ea834243032`. Truy vấn PR, Actions và Checks công khai bằng PowerShell exit 0, HTTP 200. GitHub trả 0 PR và 0 run/check cho hai nhánh ở các SHA này. Lần đọc REST tiếp theo chạm giới hạn lượt đọc (exit 1). Kiểm lại qua Git vẫn chỉ thấy PR #1–#13 (exit 0). Cả hai chưa có PR URL, run ID hoặc kết quả bốn job. Trang compare POST dùng base `codex/016-e3-learner-get`. Trang compare UI dùng base `codex/017-e3-attempt-progress`. Trình duyệt kết nối chưa khả dụng. Xem [evals.md](evals.md) cho lệnh, kết quả và giới hạn.

- **POST** có bằng chứng kỹ thuật local trên PostgreSQL cho ownership, idempotency, `baseVersion`, race, 410 và rollback, gồm lỗi tại COMMIT. Gate CI và review độc lập vẫn mở.
- **UI** có test component và Chrome E2E với Auth, Spring và PostgreSQL cô lập cho hành trình E3, gồm khôi phục sau mất ACK và thu hồi unit. Gate CI, screen reader và review độc lập vẫn mở.

## Hai draft PR có CI đạt — 07/12/2026

| PR | Base · SHA | Head · SHA | CI tại head |
|---|---|---|---|
| [POST #14](https://github.com/nguyendingluong20225878/JaLish/pull/14) · Draft | `codex/016-e3-learner-get` · `8a83279ea31d0ef11e67481ae5e9e6533712cef9` | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | [Run 47807967507](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47807967507) · 4/4 |
| [UI #15](https://github.com/nguyendingluong20225878/JaLish/pull/15) · Draft | `codex/017-e3-attempt-progress` · `80182969a10e38da3b7c52ef8f2e354c40438979` | `codex/018-e3-learning-ui` · `dd43607658574588702bc2953d4a3ea834243032` | [Run 47808044094](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47808044094) · 4/4 |

Cả hai run hoàn tất với `credential-gate`, `backend`, `frontend` và `compose-smoke` đều `success`. GitHub REST qua `Invoke-WebRequest` exit 0, HTTP 200 cho PR, run và job. `git ls-remote origin` exit 0 xác nhận branch ref và PR ref. Chi tiết lệnh, job ID, cảnh báo deprecation và giới hạn ở [evals.md](evals.md#ci-đã-xác-minh-trên-hai-draft-pr--07122026). Tại lần đối chiếu 18:24, các SHA trong bảng là head hiện hành và hai file ghi kết quả còn ở worktree local. GitHub CI và Chrome E2E trước đó cung cấp bằng chứng kỹ thuật cho hai head đã ghi.

| Gate | POST | UI |
|---|---|---|
| [ADR 0007](../../docs/adr/0007-learning-history-retention.md) | Proposed. Chờ thời hạn lưu giữ và cách xóa hoặc ẩn danh learning history. | Phụ thuộc quyết định về learning history trước khi learner thật ghi attempt. |
| Trường lạ `userId` | Chờ chọn bỏ qua hoặc trả `400`. Server hiện lấy chủ attempt từ Auth principal. | Chờ contract POST chốt. Request UI chỉ gửi sáu trường đã đặc tả. |
| Screen reader thực | Áp dụng ở PR UI. | Còn mở. Bằng chứng hiện có là bàn phím và cây accessibility trong Chrome. |
| Thử với 3–5 người học | Gate chung của E3 trước khi đánh giá lát cắt với người học. | Chưa có kết quả thử. Chỉ thực hiện sau các gate cho phép học thử. |
| Publisher duyệt học liệu thật | Chờ Publisher có năng lực EN/JA và khác tác giả xác nhận. | Chờ cùng hồ sơ duyệt cho học liệu mà UI sẽ hiển thị. |
| Reviewer kỹ thuật độc lập | Chờ ký xác nhận Auth/ownership, idempotency, `baseVersion`, race, 410 và rollback. | Chờ ký xác nhận luồng Auth, cách ly tài khoản, khôi phục attempt và ranh giới hiển thị sau ACK. |

Publisher tổng hợp trong DB thử chỉ kiểm luồng CMS với fixture. Việc duyệt học liệu thật và review kỹ thuật độc lập vẫn mở theo T002/T003. CI và kiểm fixture cũng chưa xác nhận screen reader hoặc kết quả thử với người học.

### Quyết định cần chủ dự án chốt

| Quyết định | Lựa chọn | Khuyến nghị kỹ thuật |
|---|---|---|
| ADR 0007 | **A** tách danh tính, giữ UUID tombstone và snapshot. **B** xóa attempt, answer, progress sau hạn qua đường vận hành có quyền và audit. **C** tách danh tính khi xóa tài khoản và xóa attempt quá hạn theo lịch. | Ưu tiên **A** nếu chính sách thị trường cho phép giữ dữ liệu đã tách và kiểm chứng được UUID, request hash cùng backup không còn truy ngược danh tính. Cân nhắc **B** nếu phải xóa bản ghi. Chọn **C** khi có yêu cầu hạn lưu cho cả tài khoản đang hoạt động. Dùng 30 ngày trong system spec làm mốc đề xuất để xác nhận, giữ cửa sổ idempotency tối thiểu 30 ngày. |
| Trường lạ `userId` trong POST | **A** tiếp tục bỏ qua trường dư. **B** trả `400 INVALID_ATTEMPT` cho mọi trường ngoài sáu trường đã đặc tả, riêng endpoint attempt. Cả hai lấy owner từ Auth principal. | Ưu tiên **B** trước pilot. UI hiện gửi đúng sáu trường và phản hồi rõ giúp phát hiện client gửi sai. Nếu chọn B, đồng bộ OpenAPI `additionalProperties: false`, DTO, spec và test PostgreSQL để xác nhận request bị từ chối không ghi dữ liệu, đồng thời giữ coverage replay và ownership. |

Với ADR 0007, cần chốt thị trường áp dụng, người chịu trách nhiệm, thời hạn cho tài khoản đang hoạt động và sau yêu cầu xóa, dữ liệu tổng hợp được giữ, quyền thao tác, audit và xử lý backup. Sau khi có quyết định, thiết kế đường export/xóa trong workstream riêng và kiểm trên PostgreSQL. ADR vẫn Proposed.

### Lát cắt N5 kế tiếp

Chuẩn bị một revision Self-introduction JA←EN ở trạng thái draft cho đúng một mục tiêu tự giới thiệu và một MCQ theo một sense. Ghi tác giả, nguồn và quyền cho ví dụ, prompt, đáp án, từng distractor và giải thích. Chuẩn bị cùng [checklist reviewer](review-checklist.md) để Publisher khác tác giả và reviewer kỹ thuật độc lập có thể review đúng revision/SHA. Kiểm screen reader thực cho đường nộp, chờ ACK và retry trên môi trường cô lập. Các nội dung này giữ ở phạm vi chuẩn bị trước học thử.

## UI trên base POST strict request — 07/12/2026

[PR #15](https://github.com/nguyendingluong20225878/JaLish/pull/15) được rebase trong worktree riêng lên POST `ce474de0aef957b19e0d7bc13a784b0991b3405f`, đã đạt [run 47815083372](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47815083372) 4/4. So sánh với head UI cũ `ad0389d` xác nhận toàn bộ mã web giữ nguyên và request vẫn gửi sáu trường. Web 28/28, backend 38/38 và build local đạt. [Lệnh và giới hạn](evals.md#ui-xếp-lại-trên-post-strict-request--07122026)

Worktree `codex/019-e3-self-introduction-content-draft` vẫn ở `ad0389d` với packet và ADR đang sửa local. Đồng bộ nó với head UI mới ở lượt content sau. Giữ hai PR Draft. Publisher, reviewer kỹ thuật độc lập, screen reader thực và thử với người học còn mở.

## Bàn giao packet học liệu N5 draft — 07/12/2026

- [POST #14](https://github.com/nguyendingluong20225878/JaLish/pull/14) vẫn Draft tại `80182969a10e38da3b7c52ef8f2e354c40438979`. [Run 47807967507 đạt 4/4](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47807967507).
- [UI #15](https://github.com/nguyendingluong20225878/JaLish/pull/15) vẫn Draft. Hai tài liệu ghi CI đã được commit/push ở `ad0389d0752d8dc224c8118a9b6da4f05b614635`. [Run mới 47811805678 đạt 4/4](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47811805678) trên chính SHA này.
- Nhánh local `codex/019-e3-self-introduction-content-draft` tách từ `ad0389d` sau khi xác minh CI. [Packet revision 1](self-introduction-n5-r1-packet.md) gồm một mục tiêu JA←EN, một sense và một activity `single_choice`. Gate tài liệu và kiểm tĩnh packet đều exit 0. Packet còn local theo [hướng dẫn Content](../../content/README.md) trong lúc chờ xác nhận quyền. Kết quả CI của UI áp dụng cho head gốc đã push. [Lệnh và giới hạn](evals.md#ci-sau-push-tài-liệu-ui-và-packet-học-liệu-draft--07122026)

**Content owner cần rà trực tiếp** prompt tiếng Anh, câu đích `ミナです。` khi tự giới thiệu, cách lược `私は`, và hai distractor `ミナさんですか。` và `こちらはミナさんです。`. Xác nhận nghĩa EN↔JA, mức N5, giải thích và căn cứ quyền sửa, sử dụng, phân phối cho từng thành phần. AI là nguồn đề xuất ban đầu. Người biên tập và căn cứ quyền cuối cùng còn chờ ghi nhận. Publisher khác tác giả có checklist riêng ngay trong packet.

**Các quyết định và gate còn mở.** [ADR 0007](../../docs/adr/0007-learning-history-retention.md) vẫn Proposed. Giữ UUID và `request_hash` có thể chỉ tách định danh. Chủ dự án cần chốt thị trường, thời hạn, phạm vi/cách cấp export, cách xóa hoặc tách định danh, quyền vận hành và quy tắc với backup khi hết hạn hay restore. Contract `userId` vẫn là bỏ qua trường lạ và lấy owner từ Auth principal. Đề xuất `400 INVALID_ATTEMPT` riêng ở endpoint attempt chờ quyết định. Publisher thật, reviewer kỹ thuật độc lập, screen reader thực và thử với 3–5 người học đều còn mở. Publisher tổng hợp chỉ kiểm workflow CMS trong DB thử.

**PR nhỏ kế tiếp.** Sau khi Content owner biên tập và ghi căn cứ quyền, đưa packet revision 1 cùng checklist lên một PR Draft xếp trên #15 để Publisher khác tác giả rà đúng revision/SHA. Packet vẫn ở dạng tài liệu biên tập. Catalog learner, publish flag và DB thử tiếp tục tách khỏi bước duyệt nội dung này.

## Packet local sau chỉ dẫn biên tập — 07/12/2026

[Packet revision 1](self-introduction-n5-r1-packet.md) giữ prompt, ba lựa chọn và nhãn N5 đề xuất. Đã thay feedback sau ACK đúng câu chữ chủ dự án cung cấp và ghi nguồn Japan Foundation để kiểm cách dùng. Packet vẫn là bản nháp AI. Content owner còn cần rà từng thành phần và xác nhận quyền sử dụng, sửa và phân phối. Packet chưa tracked, chưa tạo CMS revision và chưa mở PR content.

[ADR 0007](../../docs/adr/0007-learning-history-retention.md) vẫn Proposed và ghi ưu tiên B: xóa learning history có kiểm soát khi đủ điều kiện. Thị trường, thời hạn, backup và replay sau xóa còn mở. Tách định danh bằng UUID/`request_hash` chưa chứng minh ẩn danh. Lượt này không làm migration, job, API xóa hay chỉnh DB thử.

[POST #14](https://github.com/nguyendingluong20225878/JaLish/pull/14) tại `ce474de0aef957b19e0d7bc13a784b0991b3405f` thực hiện quyết định `400 INVALID_ATTEMPT` cho trường lạ, gồm `userId`. Owner lấy từ Auth principal. [UI #15](https://github.com/nguyendingluong20225878/JaLish/pull/15) đã được xếp trên POST mới tại `a3f2af0ce14adadcada15ab961e56869fc866f64`. Nhánh content 019 vẫn ở `ad0389d0752d8dc224c8118a9b6da4f05b614635`. Đồng bộ nhánh content với `a3f2af0` ở lượt sau, sau khi bảo toàn diff local.

Gate còn mở gồm quyền theo từng thành phần, Publisher khác tác giả, reviewer kỹ thuật độc lập, screen reader thực và thử với 3–5 người học. CI và fixture không xác nhận các gate này.

Bằng chứng sau push cho thấy [CI của PR #14](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47815083372) và [CI của PR #15](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47815928333) đều đạt 4/4 trên hai head đã ghi.

## Packet N5 chờ Content owner xác nhận — 07/12/2026

[Packet revision 1](self-introduction-n5-r1-packet.md) đã sẵn để Content owner rà. Giữ prompt, ba option, B đúng và nhãn “N5 đề xuất”. Feedback sau ACK khớp nguyên văn chỉ dẫn mới; giải thích lược `私は` chuyển sang ghi chú biên tập. Packet bổ sung: phân tích A/C là hai lỗi khác nhau và giới hạn chẩn đoán vì cả hai cùng có `さん`; điều kiện học trước (`[name]です`, `さん`, `か`, `こちら`) và đề xuất bước “Notice” trước MCQ cần xây sau (CMS hiện một activity mỗi unit); pair đề xuất theo mẫu diễn đạt “I'm [name]” ↔ “[name]です” với đủ trường `POST /api/v1/cms/pairs`; bảng ánh xạ provenance từng thành phần; bảng độ gần với nguồn tham khảo; bảng xác nhận 10 câu cho Content owner. Không điền tác giả, quyền, license, attribution, UUID hay trạng thái published. Packet vẫn chưa tracked; không tạo CMS revision, không seed, không bật publish flag. [Lệnh và giới hạn](evals.md#packet-n5-chờ-content-owner-pair-đề-xuất-và-screen-reader--07122026)

Lưu ý contract cho người điền CMS: attribution của unit hiện ra trong “Credits” trước submit, nên phải giống nhau giữa các option; provenance unit chỉ nhận `original`; pair chỉ có một nguồn và không có `referenceNote`, nên nguồn kiểm cách dùng (Irodori, Marugoto) chỉ ghi trong packet/PR.

**Trạng thái PR.** #14 Draft `ce474de`, #15 Draft `a3f2af0`, cả hai 4/4 CI, SHA không đổi. Nhánh 019 chỉ local ở `ad0389d`, không đồng bộ lượt này; mốc và quy trình đồng bộ ghi trong evals. Không force push.

**Gate còn mở.** Bảng xác nhận Content owner; Publisher EN/JA khác tác giả duyệt riêng pair rồi unit; reviewer kỹ thuật độc lập; screen reader thực (máy chỉ có Narrator, agent không quan sát được lời đọc; kịch bản thủ công đã có trong evals); bước Notice hoặc unit học trước trước khi mời learner; thử với 3–5 người học; ADR 0007 vẫn Proposed với ưu tiên B, chưa chốt thị trường, thời hạn, backup, replay sau xóa.

**Bước nhỏ kế tiếp sau xác nhận quyền.** Ghi câu trả lời vào bảng §5 của packet, tạo nhánh content mới từ head UI đã qua CI theo quy trình trong evals, commit packet + tài liệu, chạy gate, mở PR Draft content xếp trên #15 để Publisher rà đúng SHA.

## Packet N5 bản biên tập cuối — 07/12/2026

[Packet revision 1](self-introduction-n5-r1-packet.md) đã biên tập theo hướng nội dung chủ dự án chọn: giữ mục tiêu, prompt, A `ミナさんですか。`, B `ミナです。` (đúng), C `こちらはミナさんです。`, nhãn “N5 đề xuất” và feedback nguyên văn. Pair chốt một sense “nói tên của chính mình” với lemma nội bộ `I'm [name]`/`[name]です`, display `I'm Mina.`/`ミナです。`, reading `ミナです`, example `I'm Ken.` ↔ `ケンです。`. CMS chưa có slot/template thật; nếu cần tên động hoặc ôn mẫu tổng quát thì đề xuất contract riêng. Bước Notice dùng tên Ken là đề xuất cho PR nội dung/UI sau. Trước khi có bước dạy hoặc unit tương đương, không dùng MCQ như bài học độc lập cho learner thật.

Đề xuất `attribution` chung `JaLish` và mã nội bộ `JALISH-ORIGINAL` (không phải giấy phép mở). Phiếu xác nhận ở §5 của packet thay bảng 10 câu của lượt trước. Đã sửa câu sai trong evals về chữ Nhật trước submit. [Lệnh và giới hạn](evals.md#packet-n5-bản-biên-tập-cuối-chờ-content-owner--07122026)

**Chờ chủ dự án trả lời hai câu:**

1. Tên muốn ghi là người biên tập/tác giả chịu trách nhiệm.
2. Sau khi tự đọc và chỉnh packet, có xác nhận quyền sử dụng, sửa và phân phối cho từng thành phần (title, objective, prompt, explanation, ba option, pair), đồng ý attribution `JaLish` và mã `JALISH-ORIGINAL` không, hay có ngoại lệ nào?

**Sau xác nhận thực tế:** ghi câu trả lời vào phiếu; tạo nhánh content mới từ head UI đã qua CI và áp diff local theo quy trình trong evals; chạy gate; commit packet; mở PR Draft content xếp trên #15. Publisher khác tác giả duyệt riêng pair rồi unit. #14 (`ce474de`) và #15 (`a3f2af0`) vẫn Draft, CI 4/4. Không merge, deploy, publish hay mời learner thật.

## Hồ sơ provenance packet N5 — 07/12/2026

[Packet](self-introduction-n5-r1-packet.md) đã ghi các giá trị chủ dự án chọn: tên hiển thị `nguyendingluong20225878` cho `authorName`/`sourceAuthor`, attribution `JaLish` cho mọi thành phần unit và mã nội bộ `JALISH-ORIGINAL`. `referenceNote` cho tám thành phần (title, objective, prompt, explanation, ba option, pair) nêu AI hỗ trợ soạn nháp và tài liệu Japan Foundation chỉ dùng để kiểm cách dùng. `sourceKind=original` và `rightsBasis` vẫn CHỜ XÁC NHẬN; câu `rightsBasis` đề xuất chỉ áp sau xác nhận. Rà contract thêm một mục vào checklist Publisher: màn review CMS không hiển thị lemma, loại và định nghĩa sense JA. [Lệnh và giới hạn](evals.md#hồ-sơ-provenance-packet-n5-với-giá-trị-đã-chọn--07122026)

**Đang chờ đúng một xác nhận** (nguyên văn ở §5 của packet). Chưa có câu trả lời thì packet giữ local, không commit, push hay mở PR content. Có câu trả lời thì: ghi nguyên văn và ngoại lệ vào phiếu; áp `sourceKind=original`/`rightsBasis` chỉ cho thành phần được xác nhận; tạo worktree riêng từ head #15 mới nhất đã qua CI; áp diff local bằng `git apply --3way`, chép packet; rà diff, chạy gate; commit/push nhánh content mới; mở PR Draft trên `codex/018-e3-learning-ui`. Máy không có `gh`; nếu không có quyền tạo PR, bàn giao link compare. #14/#15 vẫn Draft, CI 4/4.

## Packet N5 đã có xác nhận quyền, nhánh content trên #15 — 07/12/2026

Content owner `nguyendingluong20225878` xác nhận quyền cho tám thành phần của [packet](self-introduction-n5-r1-packet.md), không có ngoại lệ. Lời xác nhận nguyên văn nằm ở phiếu §5. Nhánh `codex/020-e3-self-introduction-content` xếp trên head UI #15 `a3f2af0` và mang packet cùng các cập nhật ADR 0007/evals/handoff trước đây ở 019. Nhánh 019 local giữ nguyên tại `ad0389d` và không push. [Lệnh và giới hạn](evals.md#xác-nhận-quyền-packet-n5-và-đồng-bộ-lên-ui-15--07122026)

**Gate còn mở trước khi nhập CMS hoặc mời learner.** Publisher EN/JA khác tác giả duyệt riêng pair rồi unit, rà lemma/loại/định nghĩa sense JA theo §3 vì màn review CMS không hiển thị các trường này; bước Notice hoặc unit học trước; screen reader thực; reviewer kỹ thuật độc lập; ADR 0007. Không tạo CMS revision, không bật publish, không seed. Giữ #14, #15 và PR content ở Draft.

## PR Draft content #16 — 07/12/2026

[PR #16](https://github.com/nguyendingluong20225878/JaLish/pull/16) Draft xếp trên #15: head `05c3336` đạt [run 47833244775](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47833244775) 4/4. Content owner đã xác nhận quyền ở packet §5; Publisher độc lập chưa duyệt. [Chi tiết](evals.md#ci-của-pr-draft-content-16--07122026)

**Gate còn mở.** Publisher EN/JA khác tác giả duyệt riêng pair rồi unit trên đúng SHA của #16, gồm lemma/loại/định nghĩa sense JA ở packet §3; bước Notice hoặc unit học trước; screen reader thực; reviewer kỹ thuật độc lập (T003); ADR 0007 Accepted; thử với 3–5 người học. Giữ #14, #15, #16 Draft; không tạo CMS revision, publish, merge hay mời learner.

**Bước nhỏ kế tiếp.** Mời Publisher EN/JA khác tác giả rà packet trên #16 theo checklist §6 và ghi kết quả (người duyệt, ngày, SHA) vào PR. Chỉ sau khi pair được duyệt mới tạo pair draft trong CMS ở môi trường được phép.

## ADR 0008 Proposed và prompt AI review — 07/12/2026

[ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md) (**Proposed**) đề xuất cho giai đoạn nội bộ: AI review trong phiên độc lập, Content owner xử lý từng phát hiện và ký. Bước này đủ để merge tài liệu nội dung và nhập DB thử với tài khoản thử được gắn nhãn. Không mời learner thật hay publish ở môi trường có learner thật trước khi có Publisher người thật. Không dùng tài khoản thứ hai để approve nội dung thật. [Prompt và mẫu ký](ai-review-prompt.md) dùng packet blob `e87ff0a` tại `8bf3756`.

**Bước kế tiếp.** (1) Chủ dự án duyệt ADR 0008 và chuyển Accepted nếu đồng ý. (2) Chạy prompt trong một phiên mới, tốt nhất là model khác, rồi dán kết quả vào PR #16. (3) Content owner xử lý từng mục và ký theo mẫu. Gate T003, screen reader và ADR 0007 không đổi.

## ADR 0008 Accepted — 07/12/2026

[ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md) đã Accepted; ADR 0006 có chú thích bổ sung. Bước kế tiếp: chạy [prompt AI review](ai-review-prompt.md) trong phiên mới (ưu tiên model khác), dán kết quả vào PR #16, Content owner xử lý từng mục và ký. Sau đó mới merge tài liệu hoặc nhập DB thử. Không mời learner thật trước khi có Publisher người thật.

## AI review lần 1 và xác nhận lại pair — 07/12/2026

[AI review](ai-review-2026-12-07-e87ff0a.md) trên blob `e87ff0a`: Pair và Unit **Cần sửa**, không có lỗi nghĩa. Agent tự báo trùng model soạn nháp nên độc lập yếu. Content owner đổi `contextJapanese` (về mức N5) và usage note, giữ feedback và bộ option (chấp nhận giới hạn gợi ý đáp án), rồi xác nhận lại quyền cho hai trường pair trên blob `6e4463a`. Bước kế tiếp: chạy lại AI review trên SHA mới, tốt nhất ở model của nhà cung cấp khác, rồi Content owner ký kết luận theo mẫu trong [prompt](ai-review-prompt.md). [Chi tiết](evals.md#ai-review-lần-1-và-xác-nhận-lại-pair--07122026)

## AI review lần 2 và xác nhận lại pair lần 3 — 07/12/2026

[AI review lần 2](ai-review-2026-12-07-b7c26cc.md) (agent tự báo Sonnet 5.5) trên blob `b7c26cc`: Pair **Cần sửa** vì `contextJapanese` vượt mức N5; Unit **Cần sửa nhẹ**. Content owner đổi `contextJapanese` thành `はじめての人に、名前を言います。`, đổi `englishDefinition` sang “Used to…”, sửa Notice (thêm dòng về さん, vẫn là đề xuất cho lát cắt sau), rồi xác nhận lại quyền cho pair trên blob `a27d353` (packet §5). Bước kế tiếp: AI review lần 3 trên SHA mới, tốt nhất ở model của nhà cung cấp khác; sau đó Content owner ký kết luận theo mẫu trong [prompt](ai-review-prompt.md). [Chi tiết](evals.md#ai-review-lần-2-và-xác-nhận-lại-pair-lần-3--07122026)

## AI review lần 3 — 07/12/2026

[AI review lần 3](ai-review-2026-12-07-e6312e8.md) (Haiku 5.5) trên blob `e6312e8`: không còn lỗi nội dung mới; A7 mức N5 đạt. CI `600aa1e` 4/4 (run 47860667790). **Còn chặn duy nhất ở phía nội dung:** Content owner gửi câu xác nhận quyền nêu rõ phạm vi cho `contextJapanese` và `englishDefinition` (mẫu câu ở packet §5, cùng dạng lần 2). Sau đó: ghi nguyên văn vào §5, đổi trạng thái pair sang đã xác nhận, Content owner ký kết luận theo mẫu trong [prompt](ai-review-prompt.md). Chỉ sau khi ký mới merge tài liệu hoặc nhập DB thử. Publisher người thật, screen reader thực, T003, ADR 0007 vẫn mở. [Chi tiết](evals.md#ai-review-lần-3-và-ci-của-600aa1e--07122026)

## Xác nhận lần 3 hoàn tất — 07/12/2026

Content owner đã xác nhận rõ phạm vi quyền cho `contextJapanese` và `englishDefinition` (packet §5); B4b của [AI review lần 3](ai-review-2026-12-07-e6312e8.md) đã đóng. **Bước kế tiếp:** Content owner ký kết luận theo mẫu trong [prompt](ai-review-prompt.md) trên SHA mới nhất của #16. Sau khi ký mới được merge tài liệu nội dung hoặc nhập DB thử với tài khoản thử gắn nhãn. Publisher người thật, screen reader thực, T003, ADR 0007 vẫn mở. [Chi tiết](evals.md#xác-nhận-lần-3-nêu-rõ-phạm-vi--07122026)

## Gate AI review nội bộ đạt — 07/12/2026

Content owner ký kết luận ADR 0008 cho packet blob `5825a34` (SHA `203e2e9`); nguyên văn ở [evals](evals.md#content-owner-ký-kết-luận-ai-review-adr-0008--07122026). Được phép (khi chủ dự án quyết): merge tài liệu nội dung #16 sau khi #14/#15 vào nhánh đích, hoặc nhập DB thử bằng tài khoản thử gắn nhãn. Sửa nội dung sau blob này phải xác nhận quyền lại và chạy AI review mới. **Bước nhỏ kế tiếp:** dán chữ ký vào comment PR #16; rồi chọn một trong hai — chuẩn bị script nhập DB thử (cần kiểm enum `partOfSpeech` `expression` trong code trước), hoặc rà kỹ thuật #14/#15 (T003). Publisher người thật, screen reader thực, ADR 0007 vẫn mở; giữ #14, #15, #16 Draft.

## Chạy thử packet và ADR 0009 Proposed — 07/12/2026

[`SelfIntroductionPacketPostgresTest`](../../backend/src/test/java/app/jalish/SelfIntroductionPacketPostgresTest.java) chạy dữ liệu packet N5 qua CMS, learner GET và ba attempt trên PostgreSQL tạm: đạt local và CI [run 47870724062](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47870724062) (`f84b35a`, 4/4). Không có DB thử lâu dài hay publish ngoài test. [Chi tiết](evals.md#chạy-thử-packet-n5-qua-cms-learner-get-và-attempt-trên-postgresql--07122026)

[ADR 0009](../../docs/adr/0009-ai-technical-review-internal-stage.md) (**Proposed**) đề xuất AI review kỹ thuật độc lập cộng chữ ký chủ dự án cho T003 ở giai đoạn nội bộ, mỗi mục phải trỏ tới test PostgreSQL thật.

**Chờ chủ dự án:** (1) chấp thuận hoặc từ chối ADR 0009; (2) cho phép sửa nhánh UI #15 (worktree `.tools/e3-ui-strict` đang được giữ nguyên) để bọc tiếng Nhật trong `explanationEn` bằng `lang="ja"`; (3) kiểm Narrator theo kịch bản 13 bước trong evals; (4) ADR 0007.

## T003 qua AI technical review — 08/12/2026

ADR 0009 Accepted. [AI technical review](ai-tech-review-2026-12-08-ce474de-31dd703.md) đóng mọi thay đổi bắt buộc: #14 `ce474de` không đổi (T5 giữ 404 có lý do), #15 `3af69fd` sửa T8 và qua review lại. **Chờ chủ dự án:** ký kết luận theo mẫu trong [prompt](ai-tech-review-prompt.md); sau đó tự bấm merge #14 → #15 → #16, mỗi bước chờ CI. Kiểm Narrator theo kịch bản 13 bước (cần Docker Desktop chạy để có stack). Publisher người thật, reviewer kỹ thuật người thật trước production, ADR 0007 vẫn mở.
