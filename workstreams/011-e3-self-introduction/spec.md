# Spec — prototype và contract E3 để reviewer xác nhận

Tham chiếu [product spec §3–8](../../docs/spec/product-learning-spec.md), [system spec §7](../../docs/spec/system-spec.md), [ADR 0002](../../docs/adr/0002-local-demo-slice.md), [ADR 0005](../../docs/adr/0005-content-revision-boundary.md) và [ADR 0006](../../docs/adr/0006-e3-learning-boundary.md). Chủ dự án đã chốt ngữ nghĩa **1A/2A/3A** ngày 05/12/2026 và cho phép triển khai API/schema trong PR draft với fixture test/PostgreSQL. Reviewer độc lập vẫn cần trước merge hoặc mời learner học thử; PR #11 chưa có API/schema E3.

## Ranh giới đang chạy

| Khu vực | Thực trạng | E3 phải nối |
|---|---|---|
| Account | Auth thật, `/api/v1/users/me`, profile/version, user UUID từ access token | Learner đã xác minh, profile lưu `en → ja`; user lấy từ principal, không nhận từ body. |
| Vocabulary/CMS | Content `learning_pairs`/`pair_revisions`, chỉ public revision published; local publish bị khóa mặc định | Mở rộng Content CMS cho unit/activity. Publisher duyệt Anh–Nhật khác tác giả revision và kiểm đáp án, distractor, giải thích, provenance trước publish. Activity trỏ đúng `pairRevisionId` published; không tự tạo đáp án từ search. |
| Lesson hiện tại | `/api/v1/demo/*`, cookie demo, `demo_*`, sample session | Giữ riêng; không FK/copy event của demo vào bảng learner chính thức. Prototype mới cũng không gọi demo API. |

## Hành trình và state inventory

`Account đã lưu → unit → activity MCQ → submit → result → review`. Prototype dùng text EN/JA tự soạn, `source=original_prototype_fixture`, nhãn chưa duyệt; không coi là học liệu published. Review chỉ là màn giải thích lại câu vừa làm, chưa tạo lịch FSRS. Mẫu `A は B です` chỉ là nội dung minh họa.

| State | Giao diện/hành động |
|---|---|
| loading | Minh họa đang lấy unit; không phát request trong prototype, không gọi là empty. |
| empty | Giả lập không có unit đã duyệt; đường về Account preview, không kết luận catalog thật rỗng. |
| offline | Không có dữ liệu mới; giữ input, cho thử tải lại; không báo đã lưu. |
| error | Minh họa lỗi dịch vụ khi tải unit, có đường retry; không suy diễn request đã thành công. |
| activity | Một MCQ, không có `correctOptionId`/explanation trong payload/DOM trước submit. |
| submitting/unconfirmed | Khóa lựa chọn và State lab; giữ `attemptId` cùng đáp án đã nộp để retry cùng ID; không hiện kết quả khi chưa ACK. Prototype cho reviewer bấm mô phỏng ACK/mất ACK từ màn đang gửi, không phát request. |
| stale/retired | Revision cũ/thu hồi: giải thích, tải lại unit; không đổi câu hỏi âm thầm. |
| result/review | Sau ACK mới hiện đúng/sai, đáp án và giải thích; review đọc lại revision đã chấm. |

## Contract cho PR draft Content CMS đầu tiên

- `POST /api/v1/cms/units`: Editor tạo **một** unit `self-introduction` revision 1 và một activity `single_choice` revision 1 ở trạng thái `draft`; payload gồm `titleEn`, `objectiveEn`, `promptEn`, `pairRevisionId`, `options` (một đáp án đúng, distractor), `explanationEn` và provenance **gắn từng thành phần** (tác giả, loại nguồn, ghi chú nguồn tham khảo, căn cứ quyền và attribution). Server cấp UUID, không nhận `createdBy`/status từ client. Lát cắt đầu chỉ nhận `sourceKind=original`, không nhập asset ngoài; kiểm quyền thực tế vẫn do Publisher xác nhận.
- `GET /api/v1/cms/units/revisions/{id}` trả toàn bộ snapshot/đáp án/provenance cho tác giả Editor hoặc Publisher; người khác 403. `POST .../{id}/submit`, `/approve`, `/publish` dùng `{version}`; approve thêm `rightsConfirmed`. Editor tác giả submit draft; Publisher khác tác giả approve review; publish chỉ khi đã approved và cấu hình publish cho phép. Mismatch version 409; thiếu role 403; trạng thái/metadata không hợp lệ 400/409. Mỗi bước tăng version đúng một lần.
- PR CMS **không đăng ký learner GET**. Test kiểm `learning_units.current_revision_id` chỉ được trỏ sau publish và không thể trỏ draft; fixture chỉ ở PostgreSQL test. Learner GET theo Auth/profile và không lộ đáp án thuộc PR sau, như contract bên dưới.
- Published unit/activity và provenance snapshot bất biến; thay pair revision cần revision activity/unit mới. DB guard khóa tác giả tự duyệt, thiếu metadata quyền, pair revision chưa published và published mutation. Dữ liệu Content không FK/copy từ `demo_*`.

## Contract dự kiến cho các PR learner sau đó

- Content CMS giữ revision của unit/activity, prompt, đáp án, distractor và explanation cùng provenance. Content owner là **Lead biên tập JA←EN**; chưa ghi tên người duyệt. Unit đầu tiên chỉ dùng nội dung tự soạn có hồ sơ quyền sử dụng. Nguồn ngoài cần duyệt theo từng asset; thiếu người Publisher độc lập, bằng chứng quyền hoặc kiểm đúng nghĩa EN/JA thì giữ draft. Đổi pair revision tạo activity revision và unit revision mới; không sửa revision đã published.
- `GET /api/v1/learning/units/self-introduction` (PR draft riêng sau #12): `200 {unitId,unitRevisionId,titleEn,objectiveEn,activity:{activityId,activityRevisionId,type:'single_choice',schemaVersion:1,prompt,options:[{id,text}],pairRevisionId,attribution:[{componentKey,text}]},progress:{state:'not_started',version:0,persisted:false}}`. `activityId` là ID logic riêng với revision ID; V8 backfill các row V7, CMS mới cấp ID khác, và trigger nhận INSERT kiểu PR #12 bằng cách cấp logical ID trùng revision ID để rollback/rolling deploy còn tạo draft được. `attribution` chỉ chứa ghi công được phép công khai cho **title, objective, prompt và options hiện ra**, không gồm explanation. Provenance nội bộ (tác giả, nguồn, rights basis, license, ghi chú) ở CMS, không nằm trong response/OpenAPI learner. Không có `correctOptionId`, `isCorrect`, rubric hoặc explanation đáp án.
- GET bắt buộc JWT/Auth principal, user đã xác minh, role learner và `onboarding_completed_at` khác null với hướng `en → ja`; hai level độc lập được phép null. Không nhận `userId` từ query/body. Chỉ trả unit/activity và pair revision **đã published**, chưa archived; local learning publish flag mặc định false trả 404 dù DB có fixture. Không có attempt/progress table trong PR này: version `0` là baseVersion khởi tạo cho POST tương lai, **không phải ACK hay tiến độ đã lưu**. PR POST phải mở rộng GET để đọc progress đã commit cho đúng learner; không được giữ `not_started` hằng khi đã có attempt. Header `Cache-Control: no-store`.
- Lỗi GET: `401` thiếu/sai JWT hoặc account chưa xác minh; `403 PROFILE_INCOMPLETE` khi chưa lưu, `403 DIRECTION_UNAVAILABLE` cho hướng khác, `403 FORBIDDEN` khi thiếu learner role; `404 UNIT_UNAVAILABLE` cho thiếu/draft/archived/local publish khóa; `503 DEPENDENCY_UNAVAILABLE` khi Auth/Content/PostgreSQL tạm không khả dụng. Lỗi application trả `{code,message,requestId}`; Security có thể chặn 401 trước controller và trả status cùng `X-Request-Id`. Không lộ tình trạng draft qua 404.
- `POST /api/v1/learning/activities/{activityId}/attempts`: body `{attemptId,unitRevisionId,activityRevisionId,pairRevisionId,selectedOptionId,baseVersion}`; `attemptId` UUID v4 client tạo một lần. `200 {attemptId,unitRevisionId,activityRevisionId,correct,correctOptionId,explanationEn,progress:{state,version}}` sau commit. Lỗi JSON `{code,message,requestId}`; `400` validation, `401`, `403` ownership/profile, `404` không thuộc unit, `409 STALE_PROGRESS|IDEMPOTENCY_KEY_REUSED`, `410 CONTENT_RETIRED`, `503` dependency. Không retry với ID/payload khác khi kết quả mạng chưa rõ.
- Request hash chuẩn hóa gồm user, revision IDs, option và `baseVersion`. Unique `(user_id,attempt_id)`. Sau xác thực, tìm attempt đã commit của **đúng learner** trước khi xét thu hồi hoặc version hiện tại: cùng ID/hash trả response cũ; khác hash 409. Attempt mới: xác nhận revision chưa thu hồi, khóa progress learner/unit, kiểm `baseVersion`, chấm và ghi attempt/answer/progress trong **một transaction**; `progress.version` tăng đúng một lần khi commit, dù ACK sau đó có thể mất. Client chỉ báo đã lưu sau ACK. Nếu lỗi giữa các ghi, rollback cả attempt và progress. Hai attempt mới cạnh tranh cùng version: tối đa một commit. Practice không hoàn thành unit hoặc suy ra mastery.
- Progress khóa theo Auth user ID/unit ID; GET và POST không nhận userId; user B không xem/sửa attempt A. Snapshot lưu unit/activity/pair revision IDs, selected option, kết quả và response cần replay. Attempt mới trên revision đã thu hồi trả `410 CONTENT_RETIRED` và **không ghi attempt/progress**; attempt đã commit vẫn giữ audit/replay cho đúng learner theo snapshot.
- Không cache response cá nhân công khai; không ghi email, đáp án đã chọn hay token vào log. `requestId` dùng đối soát sự cố.

## Gate thử nghiệm và phát hành

Chủ dự án là Content owner và lập trình viên cho lát cắt N5 đầu; có thể code API/schema E3 trong PR draft với PostgreSQL thật và fixture **chỉ trong test**. PR #11 vẫn chỉ có prototype/contract. Nội dung thật tự biên soạn JA←EN phải ghi tác giả, nguồn tham khảo, quyền sử dụng từng prompt/option/distractor/explanation; [ba repo tham khảo](../../docs/research/reference-repos-audit.md) chỉ cho pattern, không tự cấp quyền sao chép asset. Không đưa fixture lên learner catalog. Trước merge hoặc mời người dùng học thử cần Publisher khác tác giả duyệt nội dung và reviewer kỹ thuật độc lập kiểm Auth/ownership, idempotency, `baseVersion`, race, rollback; chưa có hai xác nhận này. Xem [checklist](review-checklist.md).

Lộ trình: hoàn thiện N5 theo ma trận và gate nội dung trước, sau đó N4 → N3 → N2. Cấu trúc kỹ thuật có thể kế thừa; mục tiêu, ví dụ và đáp án mỗi level phải được biên soạn và duyệt riêng.
