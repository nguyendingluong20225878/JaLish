# Plan — DB outage error

1. Ghi contract 503 và câu hỏi review trong ADR/workstream trước khi code API.
2. Ánh xạ lỗi truy cập DB tạm thời ở API boundary, giới hạn loại exception; không đổi logic review/transaction.
3. Thêm response 503 vào OpenAPI, cập nhật client error DTO. Giữ cùng `eventId`/payload khi retry.
4. Sửa outage harness hiện có để yêu cầu đúng 503 và body, rồi kiểm sau phục hồi. Chạy Maven/PostgreSQL tests, frontend tests/build, Compose smoke và `git diff --check`.
5. Ghi bằng chứng, rủi ro còn lại và bàn giao để review. Remote CI chỉ được ghi pass khi có run thật.

Rollback: hoàn nguyên mapping lỗi, OpenAPI annotation, client DTO và contract docs; không có migration hoặc dữ liệu cần phục hồi.
