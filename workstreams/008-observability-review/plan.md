# Plan — Tín hiệu vận hành

1. Đọc diff và CI PR #1–#7; ghi review có phạm vi và lỗ hổng còn mở vào `evals.md`.
2. Tạo request filter + error DTO correlation, thêm test MockMvc cho lỗi ứng dụng và từ chối auth.
3. Bật JSON console của Spring Boot và thêm log allowlist cho worker; test không in dữ liệu giả nhạy cảm.
4. Chạy Maven/PostgreSQL, scanner và diff; tạo PR riêng trên nhánh 010, kiểm CI đúng SHA và handoff.

Không sửa API/schema/permission, không thêm telemetry service hoặc alert engine trong lát cắt này.
