# Backend

Backend Spring Boot hiện có local demo học/review cho một unit N5, Auth local, Content local và mail outbox worker chạy trong API. Code chia các package `api`, `application`, `domain`, `infrastructure`; có Flyway migration và PostgreSQL integration tests. Đây là các lát cắt phát triển, chưa phải dịch vụ production; Compose chưa có worker service độc lập theo [Foundation spec](../workstreams/000-foundation/spec.md).

`mvn test` dùng PostgreSQL thật qua embedded binaries 17.11 nếu không đặt `JALISH_TEST_DB_URL`; CI dùng PostgreSQL 17.12. Chạy cả web/API/DB/Mailpit theo [README gốc](../README.md#chạy-prototype-và-local-slice). Nếu chạy riêng `mvn spring-boot:run`, cần PostgreSQL và các env tương ứng; `JALISH_DEMO_ENABLED=true` mới đăng ký demo endpoint. Contract và trạng thái kiểm chứng nằm trong [demo N5](../workstreams/001-n5-slice/spec.md), [Auth](../workstreams/004-auth/spec.md), [Content](../workstreams/005-content/spec.md) và [Foundation evals](../workstreams/000-foundation/evals.md).

