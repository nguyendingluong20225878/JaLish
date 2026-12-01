# Workstream 002 — Harness baseline cho JaLish

## Intent

Biến một phần ranh giới kiến trúc đã chốt thành gate tự động để coding agent và người review phát hiện dependency sai ngay trong `mvn test`. Giữ workstream, evals và handoff làm nguồn trạng thái; không mở thêm agent, dịch vụ hay quyền.

## Acceptance criteria

- Có đánh giá hiện trạng dựa trên file và test thật, phân biệt bằng chứng đã có với gate còn mở.
- API chỉ gọi Application cho readiness; truy vấn JDBC nằm ở Infrastructure, không đổi response của `/health/live` và `/health/ready`.
- Một architecture test chạy trong `mvn test` và kiểm được: Domain không phụ thuộc framework/API/Infrastructure; Application không phụ thuộc API/Infrastructure; API không phụ thuộc Domain/Infrastructure/JDBC; Infrastructure không phụ thuộc API.
- Existing PostgreSQL integration tests vẫn pass, bao gồm idempotency, baseVersion, ownership và transaction rollback.
- Evals ghi lệnh, exit code, số test và giới hạn. Không gọi remote CI pass nếu chưa chạy.
- Phép kiểm outage chạy lại được đo `/health/ready` qua API trực tiếp và web proxy, xác nhận status/body, trả exit khác 0 khi timeout, sai contract hoặc vượt 5 giây; DB luôn được khởi động lại. Sửa độ trễ không làm hỏng request học/review.
- Workflow chạy một bộ gate cho mỗi lần cập nhật PR; `push` vào `main` vẫn chạy gate sau merge, tránh build song song hai lần từ cùng một commit nhánh PR.

## Ngoài phạm vi

Không đổi API/schema, ngữ nghĩa học liệu, quyền, UI hay triển khai production. Không chuyển test PostgreSQL hiện tại sang Testcontainers trong lát cắt này.
