# Spec — 503 khi PostgreSQL tạm lỗi

Nguồn: [system spec §12](../../docs/spec/system-spec.md) quy định 503 cho dependency tạm lỗi; [workstream 001](../001-n5-slice/spec.md) quy định JSON lỗi demo và retry cùng ID; [ADR 0003](../../docs/adr/0003-demo-db-outage-error.md) đã được chấp nhận cho local demo ngày 01/12/2026.

## HTTP contract cho local demo

- Khi lấy connection hoặc bắt đầu transaction thất bại do PostgreSQL không khả dụng, endpoint demo trả HTTP 503 với JSON `{code:"DEPENDENCY_UNAVAILABLE", message:"The connected demo is temporarily unavailable. Retry the same request.", requestId:"<uuid>"}`.
- Chỉ ánh xạ nhóm lỗi tài nguyên/khởi tạo transaction liên quan dependency. Lỗi SQL/schema hoặc bug không được biến thành 503 một cách tổng quát.
- Infrastructure bắt nhóm exception DB/transaction trên ranh giới `DemoService` và chuyển thành `DemoDependencyUnavailable` thuộc Application; API chỉ xử lý exception trung lập này. Gate ArchUnit chặn import Spring DAO/transaction trong API.
- Response không chứa stack trace, SQL, tên DB, URL kết nối hoặc mật khẩu.
- Write chưa có ACK: client giữ `attemptId`/`eventId` và payload để retry đúng yêu cầu. Trạng thái sau timeout vẫn có thể chưa rõ cho tới khi retry trả kết quả.
- Readiness 200/503 và bộ test idempotency/baseVersion/ownership/rollback giữ nguyên.

Không có migration vì schema không đổi. OpenAPI và client error DTO thay đổi trong cùng lát cắt.
