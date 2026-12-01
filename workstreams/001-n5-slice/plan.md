# Plan — Local N5 slice

1. Ghi contract và ADR cho local demo, copy, nội dung mẫu và scheduler.
2. Dựng prototype React có thể bấm và state inventory; tự kiểm trên browser nếu môi trường hỗ trợ.
3. Tạo Spring Boot API, Flyway PostgreSQL migration, seed mẫu local và OpenAPI; nối adapter React.
4. Kiểm attempt/review idempotency, stale version, ownership và transaction rollback trên PostgreSQL thật; build frontend/backend và `git diff --check`.
5. Rà lại toàn bộ UI theo brief giấy ấm ở `design.md`; xem screenshot thật ở 320/768/1280px, zoom 100/200%, kiểm bàn phím, screen reader, contrast và các state mặc định/empty/error/offline/stale. Sửa lỗi quan sát được và ghi bằng chứng trong `evals.md`.
6. Sau khi vòng UI đạt gate trên, chạy usability script với 3–5 người học thật, ghi quan sát và sửa điểm cản trở lớn. Chủ dự án sắp xếp người tham gia và gửi ghi chú ẩn danh; không tự đánh dấu đã xong khi chưa có ghi chú.

Rollback local: dừng Compose và tạo lại volume demo; không áp dụng cách này cho dữ liệu production. Không deploy.
