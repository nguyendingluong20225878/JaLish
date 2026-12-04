# Spec — Tín hiệu HTTP và worker

`requestId` là UUID v4 mới do server sinh, không nhận giá trị tùy ý từ client. Filter đặt ID vào request attribute và MDC, trả header `X-Request-Id` cả khi Spring Security từ chối; mọi error DTO hiện có dùng cùng ID. Không đổi status/code/message, không log request body hoặc identity.

Spring Boot 3.5 dùng structured console logging có sẵn (`ecs`), không thêm logging framework. Worker chỉ log các field cho phép: `messageId` UUID, `attempt` 1–5, `cause` là tên lớp exception; không truyền exception object cho logger. Khi attempt 5 thất bại, dùng mức ERROR để phân biệt với retry WARN. Không thay đổi transaction, retry, số lần thử hoặc email content.

Giới hạn: correlation ID chưa phải distributed trace; MDC không tự truyền sang thread khác. Log an toàn của các thư viện ngoài và mọi đường lỗi chưa được chứng minh. Cảnh báo/retention cần workstream vận hành riêng trước production.
