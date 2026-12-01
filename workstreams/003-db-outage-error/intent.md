# Workstream 003 — Lỗi DB tạm thời của local demo

## Intent

Khi PostgreSQL tạm thời không khả dụng, các endpoint demo trả lỗi 503 có JSON nhất quán để learner không hiểu nhầm thao tác đã được lưu. Đây là sửa lỗi so với [system spec §12](../../docs/spec/system-spec.md), không mở rộng tính năng học.

## Acceptance criteria

- GET unit, GET reviews, POST review và POST session qua Compose trả 503 `{code,message,requestId}` khi DB dừng; response không chứa SQL, connection string hay stack trace.
- POST review khi DB dừng không có ACK thành công. Sau phục hồi, gửi lại cùng `eventId` và payload được chấp nhận một lần; retry tiếp theo giữ nguyên version/dueAt.
- GET unit, GET reviews và POST review hoạt động như trước khi DB bình thường. Các lỗi 400/401/404/409 đã có không đổi.
- OpenAPI mô tả 503 cho demo endpoints; client DTO nhận lỗi này mà vẫn giữ cơ chế retry cùng ID.
- Test PostgreSQL thật, frontend build/test và Compose outage eval có lệnh, exit code, kết quả ghi trong `evals.md`.
- API không import exception DAO/transaction của Spring; Infrastructure phân loại lỗi DB tạm thời, Application cung cấp lỗi trung lập để API trả contract 503 đã chốt.

## Ngoài phạm vi

Không đổi schema, học liệu, UI, auth production hay Hikari timeout của workstream 002. Không tự deploy production.
