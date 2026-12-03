# Workstream 000 — Foundation

**Trạng thái:** Proposed. **Epic:** E0 trong [baseline](../../docs/spec/system-spec.md#11-kiểm-thử-backlog-và-definition-of-done).

## Mục tiêu

Dựng bộ khung có thể chạy và kiểm chứng cho ReactJS learner/CMS web responsive/PWA, Java Spring Boot API/worker và PostgreSQL bằng Docker Compose. Một developer mới có thể khởi chạy local, thấy health/readiness, xem OpenAPI và chạy CI mà không cần secret production.

## Trong phạm vi

Solution/project, dependency boundaries, Compose local, migration đầu tiên, health/readiness, OpenAPI, log/trace cơ bản, CI build/test, env example, README chạy local. Nội dung học, auth và FSRS sẽ ở workstream tiếp theo.

## Acceptance criteria

- Fresh checkout chạy được local bằng lệnh được ghi trong README.
- API health và readiness phân biệt tiến trình sống với DB sẵn sàng.
- Migration lên database mới và chạy lại không lỗi; có cách tạo DB sạch cho test.
- Khi API khởi động lại trên cùng PostgreSQL, Flyway không áp dụng lại migration, dữ liệu mẫu vẫn còn và readiness trở lại 200. Phép kiểm CI chỉ dùng database của runner riêng.
- CI build/test backend và frontend, kiểm tra format; báo đỏ khi một bước hỏng.
- Secret local được đưa qua env; không có secret thật trong repo.
- Compose local phải từ chối cấu hình thiếu `JALISH_OUTBOX_KEY` với thông báo nêu tên biến nhưng không in giá trị; phép kiểm có đối chứng cấu hình hợp lệ và không đụng `infra/.env` hiện có.
- Bảng eval/handoff phân biệt phần đã kiểm bằng CI hoặc PostgreSQL thật với contract E0 còn mở; không đánh dấu E0 Done dựa trên smoke của lát cắt demo.

