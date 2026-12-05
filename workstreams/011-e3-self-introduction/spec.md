# Spec — prototype và contract đề xuất E3

Tham chiếu [product spec §3–8](../../docs/spec/product-learning-spec.md), [system spec §7](../../docs/spec/system-spec.md), [ADR 0002](../../docs/adr/0002-local-demo-slice.md), [ADR 0005](../../docs/adr/0005-content-revision-boundary.md) và [ADR 0006 proposed](../../docs/adr/0006-e3-learning-boundary.md). Contract dưới đây **chưa được phê duyệt**; không viết API/schema phụ thuộc trước khi xử lý ADR.

## Ranh giới đang chạy

| Khu vực | Thực trạng | E3 phải nối |
|---|---|---|
| Account | Auth thật, `/api/v1/users/me`, profile/version, user UUID từ access token | Learner đã xác minh, profile lưu `en → ja`; user lấy từ principal, không nhận từ body. |
| Vocabulary/CMS | Content `learning_pairs`/`pair_revisions`, chỉ public revision published; local publish bị khóa mặc định | Activity trỏ đúng `pairRevisionId` published và provenance; không tự tạo bản dịch/đáp án từ search. |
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

## Contract đề xuất cho PR code đầu tiên

- `GET /api/v1/learning/units/self-introduction`: `200 {unitId,unitRevisionId,titleEn,objectiveEn,activity:{activityId,activityRevisionId,type:'single_choice',schemaVersion:1,prompt,options:[{id,text}],pairRevisionId,attribution},progress:{state,version}}`. `attribution` chỉ chứa thông tin nguồn/license được phép công khai; hồ sơ provenance đầy đủ nằm ở CMS. Không có `correctOptionId`, `isCorrect`, rubric hoặc explanation đáp án. Chỉ trả unit/activity **published** và pair revision published; `401` chưa Auth, `403 PROFILE_INCOMPLETE` hoặc direction khác, `404 UNIT_UNAVAILABLE` để tránh lộ draft, `503 DEPENDENCY_UNAVAILABLE`.
- `POST /api/v1/learning/activities/{activityId}/attempts`: body `{attemptId,unitRevisionId,activityRevisionId,pairRevisionId,selectedOptionId,baseVersion}`; `attemptId` UUID v4 client tạo một lần. `200 {attemptId,unitRevisionId,activityRevisionId,correct,correctOptionId,explanationEn,progress:{state,version}}` sau commit. Lỗi JSON `{code,message,requestId}`; `400` validation, `401`, `403` ownership/profile, `404` không thuộc unit, `409 STALE_PROGRESS|IDEMPOTENCY_KEY_REUSED`, `410 CONTENT_RETIRED`, `503` dependency. Không retry với ID/payload khác khi kết quả mạng chưa rõ.
- Request hash chuẩn hóa gồm user, revision IDs, option và `baseVersion`. Unique `(user_id,attempt_id)`. Cùng ID/hash trả response cũ kể cả progress đã tăng; khác hash 409. Server khóa progress của learner/unit, kiểm `baseVersion` trên attempt mới, ghi attempt/answer và progress trong **một transaction**. Nếu lỗi sau insert attempt, rollback cả attempt và progress. Hai submit cạnh tranh cùng version: tối đa một attempt mới commit; replay cùng ID vẫn trả kết quả cũ.
- Progress khóa theo Auth user ID/unit ID; GET và POST không nhận userId; user B không xem/sửa attempt A. Snapshot lưu unit/activity/pair revision IDs, selected option, kết quả và response cần replay. Revision published bất biến. Nếu nội dung thu hồi trước submit, trả 410; attempt đã commit vẫn đọc lại theo snapshot.
- Không cache response cá nhân công khai; không ghi email, đáp án đã chọn hay token vào log. `requestId` dùng đối soát sự cố.

## Quyết định chưa chốt

Xem ADR 0006: (1) quy trình duyệt/publish unit/activity và provenance của cả distractor/explanation; (2) practice attempt có tăng progress version ngay hay chỉ lưu attempt; (3) revision bị thu hồi giữa GET và POST sẽ trả 410 hay vẫn cho nộp snapshot cũ. Quy tắc tạo unit revision mới khi đổi pair revision thuộc phương án (1). Contract trên là phương án để review, không phải quyết định đã áp dụng.
