# Workstream 008 — Review và tín hiệu vận hành an toàn

**Trạng thái:** In progress. Nguồn: review PR #1–#7 ngày 04/12/2026 và [Foundation](../000-foundation/intent.md).

## Mục tiêu

Giúp người vận hành nối một lỗi HTTP với log cùng request ID và nhận tín hiệu khi worker email retry/thất bại, không ghi email, token, ciphertext hoặc request body vào log. Giữ nguyên API/schema và luồng sản phẩm.

## Acceptance criteria

- Mỗi HTTP response có `X-Request-Id` UUID do server tạo. Với lỗi JSON đã có `requestId`, header và body dùng cùng ID.
- Log console là JSON có service name; request ID được đưa vào MDC trong thời gian xử lý request rồi xóa.
- Worker email ghi message ID, số lần thử và loại lỗi khi gửi thất bại; không ghi exception message, email, verification token hoặc outbox payload. Lần thử cuối có tín hiệu riêng.
- Test kiểm correlation và không lộ dữ liệu nhạy cảm ở log worker; CI trên SHA mới xanh. Đây chưa phải full PII redaction hay hệ thống cảnh báo production.
- Review PR #1–#7 ghi rõ phạm vi kiểm, phát hiện và việc còn mở. Không tự coi self-review là review độc lập theo operating model.
