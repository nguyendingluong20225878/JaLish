# Spec — prototype và contract E3 để reviewer xác nhận

Tham chiếu [product spec §3–8](../../docs/spec/product-learning-spec.md), [system spec §7](../../docs/spec/system-spec.md), [ADR 0002](../../docs/adr/0002-local-demo-slice.md), [ADR 0005](../../docs/adr/0005-content-revision-boundary.md) và [ADR 0006](../../docs/adr/0006-e3-learning-boundary.md). Chủ dự án đã chốt ngữ nghĩa **1A/2A/3A** ngày 05/12/2026. Hình dạng API/schema bên dưới còn chờ Content owner và Auth/kiến trúc reviewer xác nhận; chưa có API/schema E3 được triển khai.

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

## Contract dự kiến cho các PR code sau gate review

- Content CMS giữ revision của unit/activity, prompt, đáp án, distractor và explanation cùng provenance. Content owner là **Lead biên tập JA←EN**; chưa ghi tên người duyệt. Unit đầu tiên chỉ dùng nội dung tự soạn có hồ sơ quyền sử dụng. Nguồn ngoài cần duyệt theo từng asset; thiếu người Publisher độc lập, bằng chứng quyền hoặc kiểm đúng nghĩa EN/JA thì giữ draft. Đổi pair revision tạo activity revision và unit revision mới; không sửa revision đã published.
- `GET /api/v1/learning/units/self-introduction`: `200 {unitId,unitRevisionId,titleEn,objectiveEn,activity:{activityId,activityRevisionId,type:'single_choice',schemaVersion:1,prompt,options:[{id,text}],pairRevisionId,attribution},progress:{state,version}}`. `attribution` chỉ chứa thông tin nguồn/license được phép công khai; hồ sơ provenance đầy đủ nằm ở CMS. Không có `correctOptionId`, `isCorrect`, rubric hoặc explanation đáp án. Chỉ trả unit/activity **đã được Publisher duyệt và published** cùng pair revision published; hiện chưa có unit này. `401` chưa Auth, `403 PROFILE_INCOMPLETE` hoặc direction khác, `404 UNIT_UNAVAILABLE` để tránh lộ draft, `503 DEPENDENCY_UNAVAILABLE`.
- `POST /api/v1/learning/activities/{activityId}/attempts`: body `{attemptId,unitRevisionId,activityRevisionId,pairRevisionId,selectedOptionId,baseVersion}`; `attemptId` UUID v4 client tạo một lần. `200 {attemptId,unitRevisionId,activityRevisionId,correct,correctOptionId,explanationEn,progress:{state,version}}` sau commit. Lỗi JSON `{code,message,requestId}`; `400` validation, `401`, `403` ownership/profile, `404` không thuộc unit, `409 STALE_PROGRESS|IDEMPOTENCY_KEY_REUSED`, `410 CONTENT_RETIRED`, `503` dependency. Không retry với ID/payload khác khi kết quả mạng chưa rõ.
- Request hash chuẩn hóa gồm user, revision IDs, option và `baseVersion`. Unique `(user_id,attempt_id)`. Sau xác thực, tìm attempt đã commit của **đúng learner** trước khi xét thu hồi hoặc version hiện tại: cùng ID/hash trả response cũ; khác hash 409. Attempt mới: xác nhận revision chưa thu hồi, khóa progress learner/unit, kiểm `baseVersion`, chấm và ghi attempt/answer/progress trong **một transaction**; `progress.version` tăng đúng một lần khi commit, dù ACK sau đó có thể mất. Client chỉ báo đã lưu sau ACK. Nếu lỗi giữa các ghi, rollback cả attempt và progress. Hai attempt mới cạnh tranh cùng version: tối đa một commit. Practice không hoàn thành unit hoặc suy ra mastery.
- Progress khóa theo Auth user ID/unit ID; GET và POST không nhận userId; user B không xem/sửa attempt A. Snapshot lưu unit/activity/pair revision IDs, selected option, kết quả và response cần replay. Attempt mới trên revision đã thu hồi trả `410 CONTENT_RETIRED` và **không ghi attempt/progress**; attempt đã commit vẫn giữ audit/replay cho đúng learner theo snapshot.
- Không cache response cá nhân công khai; không ghi email, đáp án đã chọn hay token vào log. `requestId` dùng đối soát sự cố.

## Gate triển khai còn mở

Quyết định 1A/2A/3A đã áp dụng cho **đặc tả**, không đồng nghĩa nội dung đã duyệt hoặc API đã được review. Content owner cần cung cấp hồ sơ provenance/quyền và xác nhận người Publisher khác tác giả, tính đúng EN/JA. Auth/kiến trúc reviewer cần xác nhận ownership, thứ tự replay/410, `baseVersion`, race và kế hoạch rollback PostgreSQL trước code; test trên DB thật sau code. Xem [checklist](review-checklist.md). PR #11 không chứa migration, OpenAPI hay client DTO E3.
