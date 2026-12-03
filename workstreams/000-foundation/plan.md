# Plan — Foundation

**Trạng thái:** Proposed, cần cập nhật khi bắt đầu code. Nguồn: [intent](intent.md), [spec](spec.md).

1. Chốt JDK, Spring Boot, Node/package manager, PostgreSQL image và lockfiles; ghi vào README/CI. Dùng ADR 0001 cho stack/platform.
2. Tạo Java backend build gồm api, application, domain, infrastructure, worker và tests; xác minh dependency rule.
3. Tạo `apps/web` ReactJS responsive/PWA với learner/admin route groups, TypeScript, API client và manifest. Chốt routing/state/test tooling tại E0; quyền admin vẫn kiểm tại API.
4. Dựng Compose local và env example; health/readiness; migration đầu tiên.
5. Thêm OpenAPI, log JSON, trace/correlation nền; CI build/format/test.
6. Chạy [evals.md](evals.md), sửa lỗi và ghi lệnh khởi chạy thực tế vào README.
7. Khi các lát cắt sau cung cấp bằng chứng E0, đối chiếu lại evals/handoff với code và CI hiện tại; ghi rõ phần chỉ đạt ở local demo và gate chưa chạy. Không suy ra E0 hoàn tất từ CI xanh.
8. Thêm eval cấu hình Compose thiếu/có `JALISH_OUTBOX_KEY` bằng env tạm, không khởi container; chỉ nối CI nếu kết quả ổn định trên local và runner.
9. Kiểm Flyway trên PostgreSQL thử nghiệm mới bằng hai lần migrate từ hai instance; trong CI Compose riêng, so sánh lịch sử migration và dữ liệu mẫu trước/sau restart API, đợi readiness 200. Không dùng volume demo local.

**Rủi ro:** cấu hình PWA cache nhầm response riêng tư hoặc khiến client dùng học liệu cũ; E0 đặt ranh giới app shell/public content và test cache invalidation. Migration đầu tiên phải khớp model thực tế của E0, không tự giả định toàn bộ schema đã hoàn thành. Không deploy production trong workstream này.

