# ADR 0006 — Ranh giới unit/activity/attempt E3

- Ngày đề xuất: 04/12/2026; ngày quyết định: 05/12/2026
- Trạng thái: Accepted cho lựa chọn sản phẩm 1A/2A/3A theo xác nhận của chủ dự án. **Chưa đạt gate triển khai**: Content owner và Auth/kiến trúc reviewer chưa xác nhận bằng chứng.

## Vấn đề

Auth/profile và Content pair revisions đã có đường thật; unit/attempt hiện chỉ ở demo cookie và `demo_*`. Product spec đòi unit/activity revision, nguồn/giấy phép, duyệt độc lập, đáp án ẩn trước submit và attempt idempotent. Ghép thẳng demo với Auth sẽ làm mẫu chưa duyệt trông như học liệu chính thức.

## Quyết định đã chốt

**1A — Content CMS và quyền nội dung.** Mở rộng Content CMS để quản lý unit/activity revision, đáp án, distractor, giải thích và provenance. Publisher có năng lực duyệt Anh–Nhật, khác tác giả của revision, duyệt toàn bộ snapshot trước publish. Content owner là **Lead biên tập JA←EN** (vai trò, chưa ghi tên cá nhân). Unit đầu tiên chỉ dùng học liệu tự soạn có bằng chứng quyền sử dụng được lưu; nguồn ngoài phải được xác minh quyền theo từng asset. Thiếu người duyệt hoặc bằng chứng quyền thì revision ở draft. Không coi fixture prototype/demo là nội dung được duyệt.

**2A — Practice progress.** Mỗi attempt practice mới hợp lệ tăng `progress.version` đúng một lần **trong cùng transaction commit** với attempt. Client chỉ báo đã lưu khi nhận ACK; mất ACK có thể là commit đã xảy ra. Retry cùng `attemptId` và payload trả lại kết quả đã commit, không tăng version lần nữa; cùng ID khác payload là 409. Practice không làm unit complete và không suy ra mastery. `baseVersion` kiểm attempt mới sau khi khóa progress; hai attempt mới cạnh tranh cùng version không được cùng commit.

**3A — Revision thu hồi.** Với attempt **mới**, nếu revision đã bị thu hồi trước submit thì trả `410 CONTENT_RETIRED` và không ghi attempt/progress. Attempt đã commit giữ audit và được replay với cùng ID/payload cho đúng learner, kể cả sau thu hồi. Kiểm ownership và idempotency của attempt đã có trước khi kiểm trạng thái thu hồi của attempt mới; không âm thầm thay đáp án/revision.

Ranh giới triển khai: tạo bảng/namespace learning riêng, learner lấy từ Auth principal; unit/activity published trỏ đúng `pair_revision_id` published cùng provenance. Demo `demo_*` giữ riêng và không migrate fixture. GET learner chỉ thấy published; không lộ đáp án trước submit.

Đổi pair revision không thay unit revision đã published: biên tập activity revision mới rồi unit revision mới, duyệt/publish; attempt cũ vẫn theo snapshot. Rollback code giữ bảng additive, không sửa attempt đã ghi.

## Lựa chọn khác đã cân nhắc

| Quyết định của chủ dự án | Lựa chọn khác và tác động |
|---|---|
| 1A — mở rộng Content CMS | Quy trình riêng cần thêm phân quyền, audit và publish guard đồng bộ; không chọn cho lát cắt này. |
| 2A — practice tăng version sau commit | Chỉ lưu attempt tới checkpoint giảm xung đột nhưng đổi response/projection/UI và quy tắc race; không chọn. |
| 3A — attempt mới bị thu hồi trả 410 | Cho nộp snapshot cũ có thể chấm nội dung đã biết sai hoặc thiếu quyền; không chọn. |

## Gate còn mở trước code E3 phụ thuộc

- **Content owner:** xác nhận người Publisher phù hợp và khác tác giả, tính đúng học liệu EN/JA, nguồn/giấy phép/quyền sử dụng của từng thành phần; lưu bằng chứng trong workstream/PR. Chưa có xác nhận này thì giữ draft, không publish.
- **Auth/kiến trúc reviewer trước code:** xác nhận contract ownership theo Auth principal, hash/replay idempotent, thứ tự kiểm 410, `baseVersion` và kịch bản PostgreSQL cho race/rollback. **Sau code:** chạy các kịch bản đó trên PostgreSQL thật và review kết quả; chưa có xác nhận ở cả hai bước.
- API/schema/client DTO, migration và OpenAPI chỉ viết trong PR triển khai sau khi các gate liên quan có bằng chứng. Migration additive; rollback code không xóa attempt đã commit. [Checklist](../../workstreams/011-e3-self-introduction/review-checklist.md) ghi phạm vi review; không phải biên bản đã đạt.
