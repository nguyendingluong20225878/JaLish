# ADR 0007 — Lưu giữ, xóa và ẩn danh learning history

- Ngày đề xuất: 06/12/2026
- Trạng thái: **Proposed**. Chưa chọn thời hạn hay cách xóa. Phải chốt trước khi mời người dùng đăng nhập học thử E3; chưa có người chịu trách nhiệm ký.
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

Hệ quả: hiện **không có đường hợp lệ** để xóa learning history của một người. Nếu chính sách chọn "ẩn danh", có thể giữ hàng attempt trỏ tới user UUID đã tách khỏi email. Nếu chọn "xóa", trigger và FK chặn mọi thao tác trừ khi có migration hoặc đường xóa được kiểm soát.

## Câu hỏi cần chủ dự án/pháp lý trả lời

1. Thị trường phát hành ban đầu và luật áp dụng (ví dụ Việt Nam, EU) để xác định nghĩa vụ xóa so với ẩn danh.
2. Learning history (attempt, answer, progress) có được coi là dữ liệu cá nhân cần **xóa**, hay chỉ cần tách khỏi danh tính (pseudonymize) sau thời hạn giữ?
3. Thời hạn giữ sau yêu cầu xóa: 30 ngày như system spec, hay khác? Thời hạn giữ attempt của tài khoản còn hoạt động?
4. Có cần giữ số liệu tổng hợp ẩn danh (tỷ lệ đúng theo activity revision) để rà lỗi học liệu sau khi xóa người dùng không?
5. Ai được chạy quy trình xóa, cần audit gì, và backup đã mã hóa được xử lý thế nào khi người dùng yêu cầu xóa?

## Lựa chọn để cân nhắc (chưa chọn)

| Lựa chọn | Mô tả | Tác động tới V9/code |
|---|---|---|
| A — Ẩn danh bằng tách danh tính | Giữ `app_users.id` làm tombstone, xóa email/hash mật khẩu/profile/token; attempt giữ nguyên UUID | Không cần đổi trigger hay FK. Cần chứng minh UUID và `request_hash` không còn liên kết được với người thật. Export và ẩn danh viết trong job riêng. |
| B — Xóa cứng learning history sau hạn | Xóa attempt/answer/progress rồi tombstone user | Cần migration thêm đường xóa được kiểm soát, ví dụ trigger cho phép DELETE khi có setting phiên `jalish.erasure_job` hoặc qua hàm `SECURITY DEFINER` chỉ role vận hành gọi được, kèm audit. Không dùng `ON DELETE CASCADE` (system spec cấm cho event). |
| C — Kết hợp | Ẩn danh (A) khi xóa tài khoản; xóa cứng (B) attempt quá hạn N ngày dù tài khoản còn | Cần cả hai cơ chế và job định kỳ; replay của attempt đã xóa trả lỗi được định nghĩa thay vì 200. |

Đề xuất kỹ thuật, chờ người chịu trách nhiệm quyết: bắt đầu bằng **A**, vì không phải nới bất biến audit và hợp với quy tắc "không xóa cứng `app_users` khi còn lịch sử". Chỉ thêm B nếu câu trả lời pháp lý cho câu 2 yêu cầu xóa. Dù chọn gì, cần test PostgreSQL cho export, ẩn danh/xóa, và replay sau khi ẩn danh, trước khi học thử.

## Kế hoạch trước học thử

1. Chủ dự án trả lời câu 1–5 và chọn A/B/C; ghi người chịu trách nhiệm và ngày.
2. Plan cho workstream riêng (Profile/Privacy): API `DELETE /users/me` và export, job ẩn danh/xóa, migration nếu chọn B, test PostgreSQL và runbook.
3. Cho tới khi ADR này Accepted: không mời learner thật ghi attempt và không chạy xóa/ẩn danh trên dữ liệu thật.
