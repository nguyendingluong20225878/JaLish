# E3 — Self-introduction, lát cắt học tập đầu tiên

## Intent

Learner đã xác minh và lưu profile `en → ja` cần đi từ Account đến một unit Self-introduction, làm một câu chọn đáp án theo sense/revision đã duyệt, nhận kết quả sau submit và biết trạng thái ôn. Prototype kiểm hành trình trước; bản thật chỉ đọc nội dung published và gắn attempt với user từ Auth. Không dùng `demo_*` hay session demo làm dữ liệu học chính thức.

## Acceptance criteria của PR chuẩn bị này

- Có prototype bấm được, độc lập API, ghi rõ học liệu minh họa chưa duyệt và không lưu; đi Account → unit → activity → submitting → result → review; có loading, empty, error, offline, stale, submit chưa xác nhận.
- Có state inventory, brief, contract đề xuất, ranh giới hệ thống, kế hoạch migration/OpenAPI/client/PostgreSQL và câu hỏi ADR trước code phụ thuộc.
- Có ảnh/AX ở kích thước liên quan và giới hạn kiểm chứng ghi thật. Không gọi sản phẩm là pilot.
- Quyết định 1A/2A/3A của chủ dự án được ghi trong ADR 0006 và contract; quyền học liệu, Publisher khác tác giả và Auth/kiến trúc review phải có bằng chứng riêng trước merge hoặc mời learner học thử.
- Gate mới: cho phép code API/schema trong PR draft với fixture test và PostgreSQL thật; trước merge hoặc mời learner học thử phải có Publisher khác tác giả và reviewer kỹ thuật độc lập. Chủ dự án là Content owner kiêm người triển khai; không tự tính hai review này đã đạt.

## Ngoài phạm vi PR #11 prototype/contract

Endpoint/migration E3, xuất bản unit/học liệu, toàn N5, audio/FSRS, deploy và merge.

## Acceptance criteria — PR draft learner GET sau PR #12

- Learner có JWT hợp lệ, email đã xác minh và profile đã lưu `en → ja` nhận đúng một unit/activity/pair revision published; user ID chỉ lấy từ Auth principal. Level EN/JA có thể là `null`, không chặn học.
- Chưa có attempt: `progress` là `not_started`, version `0`, `persisted=false` (giá trị khởi tạo của contract, chưa ghi DB). Response và OpenAPI không chứa đáp án, `isCorrect`, rubric, explanation hay provenance nội bộ.
- Chưa Auth 401; profile chưa lưu hoặc sai hướng 403; không có nội dung published hoặc local publish khóa 404; lỗi DB/Content phụ thuộc 503. Fixture chỉ trong PostgreSQL test, không seed learner catalog thật.
- PR chỉ có GET, client DTO, migration bổ sung logical activity ID, test và tài liệu; POST attempt/progress và UI kết nối API là PR sau. Các PR tiếp tục draft cho tới review độc lập.

## Acceptance criteria — PR draft POST attempt/progress sau PR #13

- `POST /api/v1/learning/activities/{activityId}/attempts` chấm một MCQ cho learner lấy từ Auth principal. Trường ngoài sáu trường đã đặc tả, gồm `userId`, trả `400 INVALID_ATTEMPT` và không ghi attempt, answer hoặc progress. Kết quả, đáp án đúng và explanation chỉ trả sau commit.
- Cùng learner, cùng `attemptId` và payload trả lại response đã commit, kể cả khi progress đã tăng hoặc revision bị thu hồi; khác payload `409 IDEMPOTENCY_KEY_REUSED`. Learner khác dùng cùng `attemptId` không đọc hoặc replay được attempt đó.
- Attempt mới trên revision thu hồi `410` và không ghi gì; `baseVersion` lệch `409 STALE_PROGRESS`; hai attempt mới cạnh tranh cùng version chỉ một commit; lỗi giữa các ghi rollback attempt, answer và progress.
- Mỗi attempt mới commit tăng `progress.version` đúng 1; retry không tăng thêm. Practice không đánh dấu unit hoàn thành hay mastery. GET trả progress đã commit của đúng learner.
- Migration additive, OpenAPI, client DTO, đặc tả và test PostgreSQL thật đi cùng PR. Không có UI học, FSRS, học liệu thật hoặc mở publish; local publish vẫn mặc định khóa.


## Acceptance criteria — PR draft UI học kết nối API sau PR POST

- Account có profile `en → ja` dẫn tới `/learn`. Trang chỉ hiển thị unit/activity lấy từ learner GET. Khi API trả 404 thì hiện "No reviewed unit yet", không có nội dung mẫu và không mở publish.
- Có đủ các trạng thái loading, 401, 403, 404, lỗi/offline khi tải, activity, submitting, unconfirmed, 409, 410, result và review. Trước ACK không hiện đáp án, explanation hay chữ "saved".
- `attemptId` và payload đã nộp được giữ qua reload (sessionStorage, gắn user ID, không có token/email); retry dùng đúng ID và payload đó. Lựa chọn bị khóa khi submitting/unconfirmed. Dữ liệu retry bị xóa khi ACK, sign-out, bỏ lượt, hoặc gặp 409/410/400/404.
- Sau 409/410: learner GET rồi trả lời lại với ID mới; client không tự gửi lại đáp án cũ. Sau 200 hiện `in_progress`, nói rõ không phải hoàn thành unit hay mastery.
- Bằng chứng tách rõ: test component và ảnh/bàn phím dùng fixture với response giả; contract backend kiểm trên PostgreSQL thật. Auth/browser E2E thật là gate riêng.
