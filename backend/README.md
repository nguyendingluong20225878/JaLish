# Backend

Hiện có Spring Boot local demo API cho một unit N5: `api` controller, `application` transaction service, `domain` demo schedule không phụ thuộc framework, Flyway migration và PostgreSQL integration tests. Đây chưa phải Auth/CMS/FSRS/worker production. `mvn test` dùng PostgreSQL thật qua embedded binaries 17.11 nếu không đặt `JALISH_TEST_DB_URL`; `mvn spring-boot:run` cần PostgreSQL chạy và `JALISH_DEMO_ENABLED=true`. Xem [README gốc](../README.md) và [ADR 0002](../docs/adr/0002-local-demo-slice.md).

