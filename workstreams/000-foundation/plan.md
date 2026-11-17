# Plan — Foundation

**Trạng thái:** Proposed, cần cập nhật khi bắt đầu code. Nguồn: [intent](intent.md), [spec](spec.md).

1. Chốt version cụ thể của .NET SDK, Flutter SDK, Postgres image và lockfile; ghi vào README/CI.
2. Tạo backend solution gồm Api, Application, Domain, Infrastructure, Worker và test projects; xác minh dependency rule.
3. Tạo Flutter app learner; tạo CMS Flutter Web khi shared design/auth contracts đã rõ hoặc giữ trong cùng project với entrypoint riêng theo quyết định ghi ADR. Cập nhật plan trước khi tạo cấu trúc.
4. Dựng Compose local và env example; health/readiness; migration đầu tiên.
5. Thêm OpenAPI, log JSON, trace/correlation nền; CI build/format/test.
6. Chạy [evals.md](evals.md), sửa lỗi và ghi lệnh khởi chạy thực tế vào README.

**Rủi ro:** lựa chọn một hay hai Flutter project ảnh hưởng chia sẻ code/CI; chốt bằng ADR trước task frontend tương ứng. Migration đầu tiên phải khớp model thực tế của E0, không tự giả định toàn bộ schema đã hoàn thành. Không deploy production trong workstream này.

