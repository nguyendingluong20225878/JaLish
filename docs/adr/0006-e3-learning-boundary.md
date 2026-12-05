# ADR 0006 — Ranh giới unit/activity/attempt E3

- Ngày: 04/12/2026
- Trạng thái: Proposed; cần chủ sản phẩm, Content và Auth reviewer quyết định trước API/schema E3

## Vấn đề

Auth/profile và Content pair revisions đã có đường thật; unit/attempt hiện chỉ ở demo cookie và `demo_*`. Product spec đòi unit/activity revision, nguồn/giấy phép, duyệt độc lập, đáp án ẩn trước submit và attempt idempotent. Ghép thẳng demo với Auth sẽ làm mẫu chưa duyệt trông như học liệu chính thức.

## Phương án đề xuất

Tạo namespace/bảng learning riêng, learner lấy từ Auth principal. Unit revision published trỏ activity revision published; activity snapshot trỏ chính xác `pair_revision_id` published cùng source/license/attribution của prompt, options, distractor và explanation. Publish do Publisher khác creator sau review, cùng guard nguyên tử; GET learner chỉ thấy published. Attempt giữ revision snapshot và response replay; `baseVersion` kiểm progress khi tạo attempt mới. Demo giữ nguyên và không migrate dữ liệu demo sang learner.

Đổi pair revision không thay unit revision đã published: biên tập activity revision mới rồi unit revision mới, duyệt/publish; attempt cũ vẫn theo snapshot. Thu hồi trước submit trả 410 và không ghi tiến độ; attempt đã commit replay được. Rollback code giữ bảng additive, không sửa attempt đã ghi.

## Lựa chọn cần xác nhận

| Quyết định chờ duyệt | Phương án đề xuất | Lựa chọn khác và tác động |
|---|---|---|
| 1. Ai duyệt/publish unit, activity, distractor, explanation; nguồn/license nào chấp nhận? | Mở rộng Content CMS và guard hiện có; Publisher khác người tạo duyệt toàn bộ snapshot, kể cả provenance từng thành phần. Đổi pair revision cần activity revision và unit revision mới được duyệt. | Quy trình biên tập riêng có thể phù hợp đội nội dung nhưng phải thêm phân quyền, audit, publish guard và đồng bộ hai hệ. Chưa có người duyệt hoặc license hợp lệ thì không có unit learner-visible; không seed fixture demo thành published. |
| 2. Practice MCQ có cập nhật progress ngay không? | Mỗi attempt mới được ACK tăng `progress.version` một lần theo `baseVersion`; retry cùng ID trả lại response cũ, không tăng thêm. Practice không làm unit complete hoặc suy ra mastery. | Chỉ lưu attempt đến checkpoint sẽ giảm xung đột version, nhưng cần đổi response `progress`, projection và tiêu chí “đã làm” trên UI; test race/rollback thay đổi. Chọn trước migration và contract POST. |
| 3. Revision thu hồi sau GET nhưng trước POST xử lý thế nào? | Attempt mới trả `410 CONTENT_RETIRED`, không ghi progress; UI yêu cầu tải revision mới. Attempt đã commit vẫn replay cùng ID/hash trước khi kiểm trạng thái thu hồi. | Cho nộp snapshot cũ giữ liên tục phiên học nhưng có thể chấm nội dung đã biết sai hoặc thiếu quyền; cần chính sách thời hạn và audit riêng. Không âm thầm đổi đáp án hoặc revision. |

Chủ sản phẩm quyết định ngữ nghĩa học; Content owner xác nhận người duyệt/nguồn/license; Auth và kiến trúc reviewer kiểm ownership, race, rollback. Ba quyết định này chưa được duyệt chỉ vì có phương án đề xuất.

Sau quyết định, cập nhật `workstreams/011-e3-self-introduction/spec.md`, OpenAPI/client DTO/migration/tests cùng PR code. Không xem Proposed là chấp thuận publish hoặc đổi API.
