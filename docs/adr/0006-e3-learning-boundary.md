# ADR 0006 — Ranh giới unit/activity/attempt E3

- Ngày đề xuất: 04/12/2026; ngày quyết định: 05/12/2026
- Trạng thái: Accepted cho lựa chọn sản phẩm 1A/2A/3A; gate thử nghiệm điều chỉnh ngày 05/12/2026. **Được code API/schema E3 trong PR draft với fixture test và PostgreSQL thật**. Chưa đạt gate merge hoặc mời learner học thử.
- Bổ sung 07/12/2026: [ADR 0008](0008-ai-content-review-internal-stage.md) cho phép AI review độc lập cộng chữ ký Content owner thay gate Publisher **chỉ ở giai đoạn nội bộ** (merge tài liệu nội dung, nhập DB thử). Publisher người thật khác tác giả vẫn bắt buộc trước khi mời learner thật hoặc publish ở môi trường có learner thật.

## Vấn đề

Auth/profile và Content pair revisions đã có đường thật; unit/attempt hiện chỉ ở demo cookie và `demo_*`. Product spec đòi unit/activity revision, nguồn/giấy phép, duyệt độc lập, đáp án ẩn trước submit và attempt idempotent. Ghép thẳng demo với Auth sẽ làm mẫu chưa duyệt trông như học liệu chính thức.

## Quyết định đã chốt

**1A — Content CMS và quyền nội dung.** Mở rộng Content CMS để quản lý unit/activity revision, đáp án, distractor, giải thích và provenance. Chủ dự án làm một mình, biết tiếng Nhật, là lập trình viên và đảm nhận Content owner kiêm người triển khai kỹ thuật cho lát cắt N5 đầu tiên. Publisher có năng lực duyệt Anh–Nhật, **khác tác giả revision**, duyệt toàn bộ snapshot trước publish; vai trò này chưa có người xác nhận. Unit đầu tiên chỉ dùng học liệu JA←EN tự biên soạn, lưu tác giả, nguồn tham khảo và quyền sử dụng cho **từng thành phần**. Nguồn ngoài cần duyệt theo từng asset. Ba repo trong [báo cáo tham khảo](../research/reference-repos-audit.md) chỉ cung cấp gợi ý luồng/cấu trúc, không tự cấp quyền nhập học liệu hay asset. Thiếu Publisher hoặc bằng chứng quyền thì nội dung vẫn draft. Fixture prototype/test không phải học liệu được duyệt.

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

## Gate code thử và gate phát hành

- **PR draft thử nghiệm:** chủ dự án được triển khai API/schema với fixture chỉ nằm trong test, migration additive, OpenAPI/client DTO và PostgreSQL thật. Có thể kiểm guard publish bằng giao dịch test rồi rollback; không seed fixture vào catalog learner hoặc gọi học liệu thật là published. Giữ PR draft.
- **Trước merge hoặc mời người dùng đăng nhập học thử:** Publisher khác tác giả duyệt nghĩa EN/JA, unit/activity, đáp án/distractor/giải thích, provenance và quyền từng thành phần; reviewer kỹ thuật độc lập kiểm Auth/ownership, idempotency, `baseVersion`, race, rollback trên bằng chứng PostgreSQL. Chủ dự án tự code/tự đánh giá không thay thế hai review này. Chưa có xác nhận nào được ghi là đạt.
- Lát cắt đầu chỉ một unit/MCQ; hoàn thiện N5 theo gate nội dung, sau đó xây lần lượt N4 → N3 → N2. Tái sử dụng nền tảng kỹ thuật nhưng biên soạn và duyệt nội dung riêng từng level. Rollback code không xóa attempt đã commit. [Checklist](../../workstreams/011-e3-self-introduction/review-checklist.md) ghi phạm vi review.
