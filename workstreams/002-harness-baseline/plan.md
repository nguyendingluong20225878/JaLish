# Plan — Harness baseline

1. Đánh giá hiện trạng và ghi bằng chứng trong `assessment.md`.
2. Chuyển truy vấn readiness từ API sang adapter Infrastructure qua interface Application, giữ HTTP contract.
3. Thêm ArchUnit JUnit 5 test cho các dependency đã chốt; `mvn test` trong CI hiện tại sẽ chạy gate.
4. Chạy architecture test riêng, toàn bộ backend test trên PostgreSQL thật, frontend checks liên quan nếu cần, và `git diff --check`. Ghi kết quả vào `evals.md`.
5. Bàn giao diff và các gate chưa xác minh; remote CI/PR review là bước tiếp theo.
6. Bổ sung harness đo readiness qua API và web proxy khi DB dừng, có `finally` phục hồi DB và gate 5 giây. Đo baseline, sửa điểm chờ nhỏ nhất, đo lại và kiểm request học/review cùng toàn bộ Maven tests.
7. Giới hạn trigger `push` của workflow vào `main` sau khi xác nhận cùng commit nhánh PR tạo hai run đồng thời và một lần Docker Maven build bị Maven Central HTTP 429. Giữ `pull_request` cho PR; kiểm run PR sau sửa và ghi link/kết quả.

Rollback: hoàn nguyên các file của workstream 002; không có dữ liệu hoặc migration cần rollback.
