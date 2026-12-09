# ADR 0007 — Lưu giữ, xóa và ẩn danh learning history

- Ngày đề xuất: 06/12/2026
- Trạng thái: **Proposed**. Chủ dự án ưu tiên hướng B khi đủ điều kiện. Quyết định chính sách và người ký còn mở trước khi mời người dùng đăng nhập học thử E3.
- Liên quan: [system spec §Dữ liệu cá nhân và §13](../spec/system-spec.md), [ADR 0006](0006-e3-learning-boundary.md), migration `V9__learning_attempt_progress.sql`.

## Bối cảnh

System spec quy định:
- `app_users` không xóa cứng khi còn lịch sử.
- Người dùng có thể xuất lịch sử và yêu cầu xóa.
- Khi xóa tài khoản, token bị thu hồi ngay; sau 30 ngày giữ, PII trong event được "xóa hoặc ẩn danh" theo chính sách công bố.
- Kết quả idempotency được giữ ít nhất 30 ngày.
- ADR retention theo thị trường phát hành là bắt buộc.

V9 (PR draft POST attempt/progress) hiện có:
- `learning_attempts`, `learning_attempt_answers` và `learning_progress` tham chiếu `app_users(id)` qua FK **không cascade**.
- Trigger `guard_learning_attempt_snapshot` chặn mọi UPDATE/DELETE trên attempt và answer. Mục đích: giữ audit theo 3A và replay.
- Các bảng này không lưu email hay văn bản do người dùng nhập. Dữ liệu chỉ gồm user UUID, ID nội dung, option đã chọn, kết quả, thời điểm và `request_hash` (SHA-256 có trộn user UUID).

Hệ quả: hiện **không có đường hợp lệ** để xóa learning history của một người. Tách email và hồ sơ trong khi vẫn giữ UUID, snapshot và `request_hash` có thể chỉ là tách định danh (pseudonymization). Mức độ ẩn danh còn phụ thuộc vào khả năng liên kết lại qua bảng còn giữ, log, bản export và backup. Nếu chọn xóa bản ghi, trigger và FK hiện yêu cầu migration hoặc đường xóa được kiểm soát.

## Câu hỏi cần chủ dự án/pháp lý trả lời

1. Thị trường phát hành ban đầu và luật áp dụng (ví dụ Việt Nam, EU) để xác định nghĩa vụ xóa so với ẩn danh.
2. Learning history (attempt, answer, progress) cần xóa bản ghi hay có thể giữ dữ liệu đã tách định danh? Trước khi gọi dữ liệu là ẩn danh, bằng chứng nào đủ để đánh giá khả năng liên kết lại qua UUID, `request_hash` và các kho dữ liệu khác?
3. Thời hạn giữ của tài khoản còn hoạt động và sau yêu cầu xóa là bao lâu? Xác định mốc bắt đầu tính, thời điểm thực hiện và cách giữ cửa sổ idempotency tối thiểu của system spec.
4. Phạm vi export gồm attempt, answer và progress nào? Chủ tài khoản yêu cầu và nhận bản export ra sao, trước thời điểm thu hồi quyền truy cập hay qua kênh đã xác minh khác? Có giữ số liệu tổng hợp theo activity revision sau xóa không?
5. Ai phê duyệt và vận hành xóa, cần audit gì, backup hết hạn khi nào, và khi restore sẽ áp lại yêu cầu xóa/tách định danh thế nào?

## Lựa chọn để cân nhắc (chưa chọn)

| Lựa chọn | Mô tả | Tác động tới V9/code |
|---|---|---|
| A — Tách định danh | Giữ `app_users.id` làm tombstone, xóa email/hash mật khẩu/profile/token và giữ attempt với UUID cũ | Giữ được trigger và FK hiện tại. Cần đánh giá khả năng liên kết lại qua UUID và `request_hash`. Export và tách định danh là lát cắt riêng. |
| B — Xóa cứng learning history sau hạn | Xóa attempt/answer/progress rồi tombstone user | Cần migration thêm đường xóa được kiểm soát, ví dụ trigger cho phép DELETE khi có setting phiên `jalish.erasure_job` hoặc qua hàm `SECURITY DEFINER` chỉ role vận hành gọi được, kèm audit. Không dùng `ON DELETE CASCADE` (system spec cấm cho event). |
| C — Kết hợp | Tách định danh (A) khi xóa tài khoản và xóa cứng (B) attempt quá hạn N ngày dù tài khoản còn | Cần cả hai cơ chế và job định kỳ. Cần chốt kết quả replay sau khi bản ghi bị xóa. |

**Hướng được ưu tiên:** chủ dự án chọn ưu tiên **B**, xóa learning history có kiểm soát khi đủ điều kiện. ADR vẫn Proposed. Thị trường áp dụng, thời hạn, chính sách backup và kết quả replay sau khi bản ghi bị xóa còn mở. Cần chốt các điều kiện và kiểm PostgreSQL cho export, xóa và replay trước học thử.

## Kế hoạch trước học thử

1. Chủ dự án trả lời câu 1–5 và chọn A/B/C; ghi người chịu trách nhiệm và ngày.
2. Plan cho workstream riêng (Profile/Privacy) sau khi chốt: API `DELETE /users/me` và export, job xử lý lịch sử theo phương án đã chọn, migration nếu cần đường xóa, test PostgreSQL và runbook.
3. Cho tới khi ADR này Accepted: không mời learner thật ghi attempt và không chạy xóa/ẩn danh trên dữ liệu thật.
