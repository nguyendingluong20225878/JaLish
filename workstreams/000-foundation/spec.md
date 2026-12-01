# Spec — Foundation

Tham chiếu [system-spec.md](../../docs/spec/system-spec.md) §2, §4, §9, §11. File này chỉ đặc tả lát cắt E0.

## Contract tối thiểu

- `GET /health/live`: 200 khi API process đang chạy; không phụ thuộc DB.
- `GET /health/ready`: 200 khi PostgreSQL kết nối và migration state hợp lệ; 503 khi không sẵn sàng. Không để lộ connection string hoặc exception chi tiết.
- OpenAPI endpoint chỉ hiển thị các route đã implement; dữ liệu mẫu không chứa secret.
- Worker khởi động độc lập, dùng cùng migration/schema và có log structured correlation khi xử lý job.

## Ràng buộc

- Java/Spring Boot, ReactJS, PostgreSQL và Docker theo ADR 0001; khóa JDK, Spring Boot, Node, PostgreSQL image, package manager và lockfiles tại thời điểm tạo project. React code mới dùng TypeScript.
- Spring API → Application → Domain; Infrastructure phụ thuộc Application/Domain. Domain không import Spring/JPA; unit test phải có thể chạy mà không khởi DB.
- Compose gồm React web, Spring API, worker, PostgreSQL, Mailpit; MinIO chỉ thêm khi test upload đòi hỏi.
- Chưa tạo migration giả cho toàn bộ data dictionary nếu model chưa được định nghĩa; E0 tạo cơ chế migration và bảng đầu tiên có test.

## Trường hợp lỗi

- DB tắt: liveness vẫn 200; readiness 503; API không in secret.
- Migration lỗi: API không nhận traffic; CI/integration test thất bại rõ.
- Thiếu env bắt buộc: startup fail với tên biến, không in giá trị.

