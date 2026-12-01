# ADR 0003 — HTTP 503 cho PostgreSQL outage của local demo

- Ngày: 01/12/2026
- Trạng thái: Proposed, chờ review contract
- Phạm vi: workstream 003, local demo

## Bối cảnh

[System spec §12](../spec/system-spec.md) yêu cầu 503 cho dependency tạm lỗi. Compose test hiện thấy GET unit, GET reviews và POST review trả 500 khi DB dừng; client không có ACK và cần retry cùng ID. [Workstream 002](../../workstreams/002-harness-baseline/evals.md) đã đo và ghi nhận lỗi này nhưng không đổi API trong phạm vi của nó.

## Quyết định đề xuất

1. Response tạm lỗi của demo: HTTP 503, JSON `{code,message,requestId}`, code `DEPENDENCY_UNAVAILABLE`, message chung bằng tiếng Anh và không chứa chi tiết hạ tầng.
2. Ánh xạ riêng lỗi mất tài nguyên DB hoặc không khởi tạo transaction. Lỗi SQL sai, schema sai và lỗi lập trình tiếp tục là lỗi server, không được ngụy trang thành dependency tạm thời.
3. Client giữ event/attempt ID và payload khi chưa có ACK; retry sau phục hồi dựa vào idempotency hiện có.
4. OpenAPI, client DTO và phép kiểm PostgreSQL thật cùng thay đổi. Không có migration.

## Hệ quả

Phản hồi lỗi có thể thay từ 500 sang 503 khi DB mất kết nối, phù hợp baseline. Mã lỗi mới cần người phụ trách API review trước khi gọi workstream Done. Local demo chưa thay auth/CMS/FSRS production. Hành vi khi DB mất kết nối sau khi commit nhưng trước ACK vẫn cần giải quyết bằng retry cùng ID, không suy đoán kết quả từ status.
