# AI technical review — T003 (#14 `ce474de`, #15 `31dd703`) — 08/12/2026

Theo [ADR 0009](../../docs/adr/0009-ai-technical-review-internal-stage.md). Đây là **AI technical review**, không phải reviewer kỹ thuật người thật. Prompt: [ai-tech-review-prompt.md](ai-tech-review-prompt.md).

## Điều kiện chạy và giới hạn độc lập

- Agent riêng, không nhận lịch sử viết code và không đọc `workstreams/`. Đầu vào: `git diff 8a83279…ce474de` (#14), `git diff ce474de…31dd703` (#15) và quyền đọc file tại các SHA đó bằng `git show`.
- Đã yêu cầu Sonnet; agent tự báo **Sonnet 5.5 (claude-sonnet-5-5)**, khác model viết code (Opus 5.5) nhưng cùng nhà cung cấp Anthropic.
- Agent không chạy test; CI của đúng SHA: #14 `ce474de` đạt trước đó, #15 `31dd703` [run 47874327194](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47874327194) 4/4.

## Kết quả nguyên văn

```text
Model và phiên bản: Sonnet 5.5 (claude-sonnet-5-5)
SHA đã đọc: 8a83279ea31d0ef11e67481ae5e9e6533712cef9 → ce474de0aef957b19e0d7bc13a784b0991b3405f (PR #14); ce474de0aef957b19e0d7bc13a784b0991b3405f → 31dd7032cd56ce57f33062c1830f8279b5b8e91a (PR #15). Đã đọc đầy đủ tại SHA: LearningAttemptController, LearningAttemptErrors, JdbcLearningAttemptService, V9 migration, LearningAttemptPostgresTest, SelfIntroductionPractice.tsx, pendingAttempt.ts, MixedLanguageText.tsx, SelfIntroductionPractice.test.tsx, auth/api.ts. Không đọc workstreams/. Không chạy test.

T1 — Đạt — code: LearningAttemptController.java:74-89 (userId lấy từ jwt.getSubject; field ngoài whitelist → 400 INVALID_ATTEMPT), JdbcLearningAttemptService.java:59 (requireLearningProfile), :61/:149-157 (replay lọc theo user_id), :119 (progress lọc theo user_id) — test: LearningAttemptPostgresTest#extraAttemptFieldsAreRejectedBeforeWritingOrReplaying (userId trong body → 400, 0 bản ghi), #authProfileAndValidationRejectWithoutWriting (401/403/CSRF 403/400, 0 ghi), #learnersCannotReadOrReplayEachOthersAttempts (cùng attemptId nhưng khác learner → không replay chéo, GET tách theo user). Test chạy EmbeddedPostgres/DB thật qua MockMvc. Ghi chú: điều kiện "403 không có quyền ghi attempt của người khác" được bảo đảm bằng cấu trúc (không có tham số userId), không có test kiểu truy cập chéo bằng id.

T2 — Đạt — code: JdbcLearningAttemptService.java:136-146 (hash gồm learner, activityId, mọi field chấm điểm, baseVersion), :148-163 (khác hash → 409 IDEMPOTENCY_KEY_REUSED), V9:31 UNIQUE(user_id,attempt_id) — test: LearningAttemptPostgresTest#lostAckRetryReplaysAndStaleOrReusedKeysAreRejected (replay trả cùng body, count attempts/answers/version không đổi; đổi option hoặc baseVersion → 409), #retiredContentRejectsNewAttemptsButReplaysCommittedOnes. Ghi chú nhỏ: activityId khác trong path với cùng attemptId có trong hash nhưng chưa có test riêng.

T3 — Đạt — code: JdbcLearningAttemptService.java:80-90 (INSERT placeholder + SELECT … FOR UPDATE + so version), :106-110 (UPDATE … WHERE version=?), V9:12,27,33 (CHECK, UNIQUE(user_id,unit_id,result_version)) — test: #lostAckRetry… (baseVersion 0 và 7 sau khi version=1 → 409 STALE_PROGRESS, count không đổi), #twoNewAttemptsOnTheSameVersionCannotBothCommit, #failureBetweenWritesRollsBack… (placeholder cũng rollback). Ghi chú: Jackson mặc định ép "baseVersion":0.9 hoặc "0" thành 0 (coercion); hash dùng giá trị đã parse nên nhất quán, nhưng nên bật chặn coercion nếu muốn hợp đồng chặt (không có test).

T4 — Đạt (có khoảng trống test) — code: JdbcLearningAttemptService.java:80-89 (khóa hàng progress rồi replay lại sau khi có khóa), V9:31,33 — test: #twoNewAttemptsOnTheSameVersionCannotBothCommit (cùng baseVersion, cả trường hợp version 0 của user mới: ra đúng {200,409}; có chặn thật trên khóa bằng pg_stat_activity), #concurrentRetryOfOneAttemptIdCommitsOnce (cùng attemptId+payload → hai 200 giống nhau, 1 bản ghi). Khoảng trống: không test (a) cùng attemptId đồng thời ở version 0 của user mới, (b) cùng attemptId khác payload đồng thời, (c) đua giữa submit và archive/đổi current revision (FOR SHARE ở :176 chưa được test đồng thời).

T5 — Cần người quyết — code: JdbcLearningAttemptService.java:63-69 (404 UNIT_UNAVAILABLE khi tắt cờ publish; 404 ACTIVITY_UNAVAILABLE khi snapshot không có hoặc status khác published; 410 CONTENT_RETIRED khi không còn current/unit archived/pair không live), :165-181 — test: #retiredContentRejectsNewAttemptsButReplaysCommittedOnes (unit archived, pair archived → 410, không ghi, replay vẫn 200), #supersededRevisionRejectsNewAttemptsButReplaysCommittedOnes (revision cũ → 410; ID lẫn revision → 404; không ghi). Lý do: revision từng published rồi bị đổi sang trạng thái không-published (nếu DB cho phép) sẽ trả 404 thay vì 410 và không có test cho nhánh status != 'published' ở :66; cần quyết định ADR 0006 muốn 404 hay 410 cho trường hợp này. Các nhánh đã test đều đúng mã và không ghi.

T6 — Đạt — code: JdbcLearningAttemptService.java:47-56 (TransactionTemplate; DataAccessException/TransactionException → LearningDependencyUnavailable → 503 qua LearningAttemptErrors.java), V9:46-78 — test: #commitFailureReturns503AndLeavesNoAttempt (constraint trigger deferred làm COMMIT thất bại; kiểm cause là TransactionException; 0 attempt/answer/progress; retry cùng attemptId thành công 1 lần), #failureBetweenWritesRollsBackAttemptAnswerAndProgress (trigger lỗi ở UPDATE progress → rollback cả attempt, answer, placeholder). Cả hai chạy trên PostgreSQL thật.

T7 — Đạt — code: LearningUnitService/JdbcLearningUnitService (GET không chứa đáp án; chỉ thêm progress của chính learner), SelfIntroductionPractice.tsx:167-169 (trước ACK chỉ hiện prompt/options), :205-233 (đáp án/giải thích chỉ trong view result/review sau ACK) — test: LearningAttemptPostgresTest#lostAckRetry… (regex trên GET sau attempt không chứa isCorrect|correctOptionId|explanationEn|rubric|"correct"), LearningContentPostgresTest (GET không có explanationEn/rightsBasis), SelfIntroductionPractice.test.tsx#answer, explanation and saved state appear only after the server ACK và #lost ACK keeps the answer locked… (không có "Correct answer"/"saved by the server" trước ACK). Ghi chú: test UI dùng mock API (không PostgreSQL), nhưng phần backend đã có test thật. GET trả attribution text (credit) cho learner: cần xác nhận đó là nội dung được phép công khai, không phải provenance nội bộ (rightsBasis/author đã bị loại theo test).

T8 — Không đạt (một phần) — code: SelfIntroductionPractice.tsx:77-97 (lưu pending trước khi gửi, retry dùng đúng pending.request; 409/410/400/404 xóa pending; 401→signed_out, 403→profile_needed; 503/mạng→unconfirmed), pendingAttempt.ts:8-15 (chỉ userId/activityId/prompt/options/request, không token/email), MixedLanguageText.tsx, :43 (lang="ja" cho option), :216,:226 — test: SelfIntroductionPractice.test.tsx#lost ACK keeps the answer locked and retries the same attemptId and payload, #a reload restores the pending attempt…, #a reload discards a different user's pending attempt…, #the retry record never contains tokens or email, #load error %i %s has its own state (401/403/404/503 ở GET), #%i %s reloads the unit… (409 x2, 410 ở POST), #answer, explanation… (lang="ja" cho は/です). Lỗi/thiếu: (1) 404, 400 ở POST (trạng thái "changed", :89-91) và 401/403 ở POST (:92-93) không có test nào; (2) prompt, titleEn, objectiveEn, attribution (:159-173) hiển thị không qua MixedLanguageText nên tiếng Nhật trong các chuỗi này sẽ không có lang="ja", và fixture không có tiếng Nhật trong prompt nên test không bắt được; (3) 503 ở GET dùng chung trạng thái load_error với mọi lỗi khác (có test tiêu đề riêng nhưng không phân biệt với lỗi mạng), 503 ở POST dùng chung trạng thái unconfirmed với mất ACK (hợp lý); (4) toàn bộ test T8 là mock, không có test tích hợp với backend (chấp nhận được cho UI nhưng nên ghi rõ). Đề xuất: bọc prompt/title/objective/credits bằng MixedLanguageText, thêm test cho POST 404/400/401/403 và cho prompt có tiếng Nhật.

X1 — Đạt (một ghi chú) — code: LearningAttemptController.java:76 (Cache-Control no-store), auth/api.ts:15-17 (CSRF header), JdbcLearningAttemptService.java:23-27 và test log — test: #authProfileAndValidationRejectWithoutWriting (POST thiếu CSRF → 403), #lostAckRetry… (CapturedOutput không chứa option id, đáp án, email, bearer). SQL đều tham số hóa (chỉ test dùng nối chuỗi với UUID tự sinh). Ghi chú: pending attempt lưu trong sessionStorage chứa prompt/options (nội dung đã publish, không bí mật); sign-out xóa pending (Workspace.tsx) nên sau mất ACK + đăng xuất người học mất khả năng retry cùng attemptId và phải trả lời lại (sẽ nhận STALE_PROGRESS rồi trả lời lại; không sai dữ liệu nhưng có thể đếm hai lần nếu server đã commit).

X2 — Đạt — code: LearningAttemptController (API) chỉ phụ thuộc application.LearningAttemptService/AuthProblem; JdbcLearningAttemptService nằm trong infrastructure, implements interface application; JdbcLearningUnitService (infrastructure) gọi application.LearningAttemptService. Controller tự parse JsonNode bằng ObjectMapper và gọi trực tiếp service (không có Domain nên không vi phạm). Không thấy Domain phụ thuộc framework trong diff. Không có test ArchUnit riêng cho phần này.

X3 — Đạt (với ghi chú) — code: V9__learning_attempt_progress.sql:4-78 — test: FoundationMigrationTest (đếm migrations 4 và 2 khi nâng cấp từ V7 có draft, không viết lại dữ liệu cũ), LearningAttemptPostgresTest#lostAckRetry… (UPDATE/DELETE bị trigger chặn với 23514; chèn trùng result_version bị UNIQUE chặn). Migration chỉ thêm bảng/hàm/trigger (additive, không phá dữ liệu); không có script undo (Flyway community, chấp nhận nếu quy ước repo là forward-only). Ràng buộc khớp T1–T4: UNIQUE(user_id,attempt_id), UNIQUE(user_id,unit_id,result_version), CHECK result_version=base_version+1, CHECK is_correct=(selected=correct), trigger kiểm snapshot published. Ghi chú: trigger chặn DELETE nên mọi luồng xóa tài khoản/ẩn danh theo ADR 0007 phải xử lý FK (app_users, learning_units...) bằng đường riêng; trigger snapshot chỉ kiểm lúc INSERT nên học liệu về sau đổi trạng thái không ảnh hưởng bản ghi cũ (đúng ý audit). learning_progress không có FK/trigger chặn sửa trực tiếp ngoài service, và last_attempt_id không có FK.

Tóm tắt:
  PR #14: Cần sửa (nhẹ; chủ yếu T5 cần quyết định mã 404/410 cho revision không published và bổ sung test đồng thời còn thiếu ở T4)
  PR #15: Cần sửa (T8: lang="ja" thiếu cho prompt/title/objective/credits; thiếu test cho POST 404/400/401/403)
  Các thay đổi bắt buộc trước khi merge:
   1. PR #15: bọc prompt, titleEn, objectiveEn, attribution bằng MixedLanguageText (hoặc chứng minh các trường này không bao giờ chứa tiếng Nhật), kèm test có tiếng Nhật trong prompt.
   2. PR #15: thêm test UI cho POST trả 404/400 (trạng thái "changed", pending bị xóa), 401 (signed_out, pending giữ lại) và 403 (profile_needed).
   3. PR #14: quyết định (ghi vào ADR 0006) mã trả về cho revision/unit không ở trạng thái published nhưng không archived (hiện là 404 ở JdbcLearningAttemptService.java:66-67) và thêm test cho nhánh đó; nên thêm test đồng thời cùng attemptId ở version 0 và cùng attemptId khác payload (không chặn merge nếu tác giả chấp nhận rủi ro đã ghi).
  Giới hạn của bản review này: Chỉ đọc diff và file tại SHA, không chạy test, build, Flyway hay trình duyệt, nên không xác nhận được test thực sự xanh, hành vi lock thực tế hay UI thực tế. Không đọc các file ngoài những file liệt kê (ví dụ AuthService.requireLearningProfile, V7/V8, cấu hình bảo mật, OpenAPI sinh ra, học liệu CMS) nên T1 (quyền theo role) và T5 (trạng thái revision hợp lệ) dựa vào test và mô tả trong diff. Test UI là mock, không chứng minh tích hợp với backend. Không đánh giá a11y/visual (không có screenshot) và không xem CSS.
```

## Xử lý (08/12/2026, chờ chủ dự án ký)

| Mục | Xử lý | Bằng chứng |
|---|---|---|
| T8 (1), bắt buộc 2 | **Sửa** trên #15 `ff6a7e5`: test POST 400/404 (trạng thái “changed”, xóa pending) và 401/403 (trạng thái riêng, giữ pending để thử lại sau khi đăng nhập). | `SelfIntroductionPractice.test.tsx`; web 36/36. |
| T8 (2), bắt buộc 1 | **Sửa** trên #15 `ff6a7e5`: title, objective, prompt (cả bản pending/review) và credits đi qua `MixedLanguageText`; test có tiếng Nhật trong title, objective, prompt và credits. | Như trên. |
| T8 (3), (4) | Giữ. 503 khi POST dùng chung trạng thái “unconfirmed” là chủ đích (server có thể đã commit). Test UI dùng mock; tích hợp backend được kiểm bằng `LearningAttemptPostgresTest` và `SelfIntroductionPacketPostgresTest`. | — |
| T5, bắt buộc 3 | **Giữ 404**, không đổi ADR 0006. V7 `guard_learning_unit_revision`/`guard_learning_activity_revision` chặn mọi UPDATE trên revision `published` (lỗi 23514), nên revision đã từng published không thể quay về trạng thái khác. Nhánh `status != 'published'` chỉ gặp revision chưa từng published (draft/in_review/approved), vốn chưa từng hiện cho learner, nên 404 `ACTIVITY_UNAVAILABLE` là đúng. Revision bị thay thế hoặc archive trả 410 và đã có test. | `V7__learning_content_cms.sql` (trigger guard). |
| T4 khoảng trống (a)–(c) | Giữ, ghi rủi ro. Reviewer ghi “không chặn merge”. (a) và (b) đều đi qua cùng `UNIQUE(user_id,attempt_id)` và khóa progress đã có test; (c) do `FOR SHARE` bảo vệ, chưa có test đồng thời. Bổ sung test khi làm lát cắt kế tiếp. | — |
| T1, T2, T3 ghi chú | Giữ. Coercion `baseVersion` của Jackson nhất quán với hash; chặn coercion là cải tiến sau. | — |
| T7 ghi chú attribution | Giữ. Attribution là chuỗi công khai (`JaLish`), provenance nội bộ không trả ra (đã có test, kể cả `SelfIntroductionPacketPostgresTest`). | — |
| X1 ghi chú sign-out | Giữ, ghi rủi ro: đăng xuất khi đang mất ACK sẽ mất bản ghi chờ; server không ghi sai dữ liệu. | — |
| X3 ghi chú | Giữ. Repo dùng Flyway forward-only. Trigger chặn DELETE là đầu vào cho ADR 0007. | — |

#14 không đổi code. #15 đổi ở `31dd703` → `ff6a7e5` → `3af69fd`.

## Review lại phần sửa T8 lần 1 (`ff6a7e5`)

Agent riêng, chỉ nhận diff `31dd703..ff6a7e5`, hai thay đổi bắt buộc và quyền đọc file tại SHA; agent tự báo **Claude Sonnet 5.5 (claude-sonnet-5-5)**. Nguyên văn:

```text
Model và phiên bản: Claude Sonnet 5.5 (claude-sonnet-5-5)

SHA đã đọc: ff6a7e5759fb0d13d41525558486068dfe61c18d. Tôi đọc trực tiếp bằng `git show` các file `SelfIntroductionPractice.tsx`, `SelfIntroductionPractice.test.tsx`, `MixedLanguageText.tsx`, `api.ts`, và đọc `pr15-fix.diff`. Tôi chưa chạy test.

B1 — Đạt, nhưng còn hai lỗ hổng nhỏ
- `SelfIntroductionPractice.tsx:159` (titleEn ở view unit), `:160` (objectiveEn), `:166` (titleEn ở view activity), `:167` (prompt) và `:173` (attribution) đã bọc `MixedLanguageText`. Mỗi đoạn tiếng Nhật được bọc trong span `lang="ja"` riêng.
- Tôi cũng thấy `:178` (prompt ở submitting/unconfirmed) và `:223` (prompt ở review) đã được bọc.
- Test `Japanese inside English unit copy and credits is marked lang="ja"` (`SelfIntroductionPractice.test.tsx:215-229`) có tiếng Nhật trong prompt.
  - Nếu bỏ bọc ở `:167`, `'学生'` không còn được đánh dấu nên test fail, vì các option chỉ có span trọn câu `私は学生です。`.
  - Nếu bỏ bọc ở `:159` hoặc `:160`, test cũng fail ở assertion thứ nhất.
  - Nếu bỏ bọc ở `:166`, test fail vì khi đó view unit đã unmount nên `自己紹介` chỉ có thể đến từ heading của activity.
  - Nếu bỏ bọc ở `:173`, test fail vì `編集部` nằm trong `<details>` đóng nhưng vẫn có trong DOM.
- Lỗ hổng 1: `:178` và `:223` không có test bắt lỗi. Fixture mặc định có prompt tiếng Anh thuần, và test mới chỉ mở view unit và view activity. Có thể bỏ bọc hai chỗ này mà không test nào fail.
- Lỗ hổng 2: regex trong `MixedLanguageText.tsx:5` không phủ kanji mặt phẳng bổ sung (U+20000 trở lên). Mức độ rất thấp.
- Heading focus và accessible name không bị ảnh hưởng: `focusKey` giữ nguyên và chỉ có thêm span lồng trong `<h1>`.
- Accessible name của radio không đổi, vì `OptionList` không bị đụng tới.

B2 — Đạt, nhưng test 401/403 có hạn chế
- Mã nguồn: 400/404 ở `:89-91` xóa pending và đặt `reason: 'changed'`. 401 ở `:92` và 403 ở `:93` giữ pending.
- Test `%i %s reloads the unit and asks for a new answer...` (`test.tsx:174-199`) có thêm hai dòng `[400,'INVALID_ATTEMPT']` và `[404,'ACTIVITY_UNAVAILABLE']`, đều mong đợi heading `Your progress changed`.
  - Test kiểm `stored()` là null, kiểm không gửi lại đáp án cũ, và kiểm attemptId mới cùng baseVersion mới.
  - Nếu bỏ nhánh 400/404, view rơi vào `unconfirmed`, heading thành `Not confirmed yet` nên test fail.
- Test `POST %i %s shows its own state and keeps the pending attempt...` (`test.tsx:201-213`) bao gồm 401 → `Sign in to practise` và 403 PROFILE_INCOMPLETE → `Your learning profile is needed`.
  - Test kiểm `stored()` chứa attemptId, kiểm submit được gọi đúng 1 lần, và kiểm không có nội dung đáp án.
  - Nếu 401 hoặc 403 xóa pending, hoặc rơi vào `unconfirmed`, test fail.
- Hạn chế 1: tên test nói "retry after sign-in" nhưng không có bước đăng nhập lại hay mount lại component để chứng minh `load()` khôi phục sang `unconfirmed`.
- Hạn chế 2: test không phủ POST 403 với `DIRECTION_UNAVAILABLE` hoặc `FORBIDDEN`. Nhánh nội dung của `profile_needed` ở `:138-142` được chia theo code nhưng test POST chỉ dùng `PROFILE_INCOMPLETE`.
- Hành vi cần lưu ý: sau POST 403, pending vẫn còn. Khi quay lại trang, `load()` ở `:60-63` hiện `unconfirmed` trước khi kiểm profile. Người học phải bấm Retry để gặp lại 403, hoặc bấm Discard. Việc này chấp nhận được và không bị test chặn.

Khác
- Lỗi còn sót, đáng sửa: `SelfIntroductionPractice.tsx:141` có chuỗi tĩnh learner nhìn thấy `'Save your learning profile with English → 日本語 before starting this unit.'` trong `<p role="alert">`. Chuỗi này chứa `日本語` mà không có `lang="ja"`, trong khi `:124` đã bọc đúng. Cách sửa là bọc `日本語` bằng span `lang="ja"` hoặc dùng `MixedLanguageText`. Không có test nào kiểm chuỗi này.
- Các chuỗi còn lại, gồm `explanationEn` (`:217`, `:230`), tên option (`:43`, `:225`, `:216`, `:229`) và chuỗi tĩnh ở các view khác, đều đã đúng hoặc không chứa tiếng Nhật.
- Tôi không thấy hồi quy ở pending attempt, idempotency hay luồng 409/410.

Kết luận T8 trên ff6a7e5: Cần sửa. Hai thay đổi bắt buộc B1 và B2 đã được đáp ứng, nhưng `:141` còn tiếng Nhật chưa có `lang="ja"`. Khuyến nghị thêm một test cho `profile_needed` và một test cho prompt tiếng Nhật ở view submitting/unconfirmed/review.

Giới hạn của bản review này:
- Tôi chỉ đọc mã tĩnh và chưa chạy vitest, `tsc` hay lint. Các nhận định "bỏ sửa thì test fail" là suy luận từ mã, chưa thử đột biến thực tế.
- Tôi chưa kiểm CSS (`learning.css`), screenshot, hay đọc bằng screen reader thật.
- Tôi chưa đọc backend và OpenAPI, nên chưa xác nhận mã 400/404/403 của POST khớp hợp đồng server.
- Ký tự trong dải regex hiển thị không rõ nên các dải Unicode ở trên là suy đoán từ mã nguồn.
```

| Mục | Xử lý ở `3af69fd` |
|---|---|
| `:141` `日本語` thiếu `lang="ja"` | **Sửa**: bọc `<span lang="ja">日本語</span>`; test `POST 403 PROFILE_INCOMPLETE marks 日本語 in the alert as Japanese`. |
| Lỗ hổng 1 (prompt ở saving/unconfirmed/review chưa có test) | **Sửa**: test `a Japanese prompt keeps lang="ja" while saving, unconfirmed and in review`. |
| Lỗ hổng 2 (kanji mặt phẳng bổ sung) | **Sửa**: regex dùng escape `\u` tường minh, cờ `u`, thêm dải `\u{20000}-\u{3134F}`; test với `𠮷田`. |
| Hạn chế 1, 2 của B2; 403 rồi reload hiện “unconfirmed” | Giữ. Khôi phục pending sau reload đã có test riêng (`a reload restores the pending attempt…`); 403 các mã khác dùng cùng nhánh code. |

Web 38/38, `tsc -b` exit 0.

## Review lại phần sửa T8 lần 2 (`3af69fd`)

Agent riêng, chỉ nhận diff `ff6a7e5..3af69fd`, các mục còn mở và quyền đọc file tại SHA; agent tự báo **Sonnet 5.5 (claude-sonnet-5-5)**. Nguyên văn:

```text
Model và phiên bản: Sonnet 5.5 (claude-sonnet-5-5)
SHA đã đọc: 3af69fd066967e382554eaf83322151a7d5825a9. Tôi đọc diff và hai file nguồn đầy đủ tại SHA này bằng `git show`. Tôi không chạy test.

C1 — Đạt — SelfIntroductionPractice.tsx:141 — Alert PROFILE_INCOMPLETE nay bọc `日本語` trong `<span lang="ja">`. Test 'POST 403 PROFILE_INCOMPLETE marks 日本語…' (SelfIntroductionPractice.test.tsx, dòng mới 59-66) kiểm `[lang="ja"]` trong `role="alert"` bằng `['日本語']`. Nếu bỏ sửa, alert không có span nên test sẽ fail. Test này bắt được lỗi.

C2 — Đạt, nhưng test chỉ là hồi quy — test dòng mới 37-57. Test kiểm `.learn-prompt [lang="ja"]` bằng `['学生']` ở ba view: unconfirmed, submitting (sau Retry) và review. Luồng mock hợp lý: lần 1 reject TypeError, lần 2 promise treo rồi resolve bằng `ack(submit.mock.calls[1][1])`. Các view này đã dùng MixedLanguageText (dòng 178 và 223) từ trước. Vì vậy test này không gắn với bản sửa lần này. Nó pass cả khi không sửa và chỉ chặn việc ai đó sau này bỏ MixedLanguageText. Điều đó chấp nhận được, vì khuyến nghị (b) chỉ yêu cầu có test. Alert profile_needed thì có test thật ở C1. Tôi chưa thấy test cho nhánh DIRECTION_UNAVAILABLE và nhánh còn lại, nhưng hai chuỗi đó không có tiếng Nhật.

C3 — Đạt — MixedLanguageText.tsx:5 — Cú pháp đúng: dải `\u{20000}-\u{3134F}` đi với cờ `u` và `g`. tsconfig target là ES2022 nên không vướng. Tôi đã so từng dải với regex cũ: `　-〿` = U+3000-303F, `぀-ヿ` = U+3040-30FF, `ㇰ-ㇿ` = U+31F0-31FF, `㐀-䶿` = U+3400-4DBF, `一-鿿` = U+4E00-9FFF, `＀-￯` = U+FF00-FFEF. Phần BMP giữ nguyên, nên việc tách chuỗi cũ không đổi. Cờ `u` làm `match.index` và `match[0].length` vẫn tính theo đơn vị UTF-16, nên `slice` đúng. Dải mới phủ CJK Ext B-F (U+20000-2FA1F) và Ext G (U+30000-3134F). Test 'Name 𠮷田 here' (dòng 9-10) tách đúng 3 run. Với regex cũ, 𠮷 là cặp surrogate nên không khớp và test sẽ fail. Test này bắt được lỗi.

Khác —
- Tôi rà SelfIntroductionPractice.tsx đầy đủ và không còn chuỗi learner nào chứa tiếng Nhật mà thiếu lang="ja". Dòng 124 có span. Tiêu đề, mục tiêu, prompt, credits, giải thích và review đều đi qua MixedLanguageText. Option text, correctText và chosenText đều có `lang="ja"` (dòng 43, 216, 225, 229). Các chuỗi còn lại (148, 154, 170, 185, 191...) chỉ có tiếng Anh, ký tự → và ’ không phải tiếng Nhật.
- Nhận xét nhỏ, không chặn: regex phủ dải CJK Ext A-G, Hiragana/Katakana, dấu câu CJK và dạng full-width. Nó không phủ U+31F0 trở xuống phần Katakana Phonetic Extensions ngoài 31F0-31FF (đã có), không phủ CJK Compatibility Ideographs (U+F900-FAFF) và không phủ U+2FF0 trở xuống. Dải F900-FAFF là ký tự tương thích như 豈. Nội dung N5 thực tế ít gặp, nên đây là ghi chú về phạm vi, không phải lỗi.
- `Which sentence uses 学生?` khớp đúng `学生` và dấu `?` thường (ASCII) nằm ngoài run, nên test C2 chính xác.

Kết luận T8 trên 3af69fd: Đạt

Giới hạn của bản review này: Chỉ đọc tĩnh. Tôi không chạy vitest hay tsc, nên "test fail nếu bỏ sửa" là suy luận từ mã. Tôi không xem toàn bộ file test ngoài phần diff và các dòng `ack`/`openActivity`. Tôi không kiểm CSS hay hành vi trình đọc màn hình thật. Tôi không đọc workstreams/.
```

Xử lý: giữ ghi chú về CJK Compatibility Ideographs (U+F900–FAFF), vì không gặp trong nội dung N5 hiện có. **Mọi thay đổi bắt buộc của AI technical review đã đóng.** #14 `ce474de` (không đổi), #15 `3af69fd`. Chờ chủ dự án ký theo mẫu trong [prompt](ai-tech-review-prompt.md).
