# Hướng dẫn agent — JaLish

Đọc [intent.md](intent.md), [đặc tả chương trình](docs/spec/product-learning-spec.md), [đặc tả hệ thống](docs/spec/system-spec.md) và workstream đang làm trước khi sửa code. File này là hướng dẫn vận hành; đặc tả và ADR quyết định hành vi sản phẩm.

- Bắt đầu phiên bằng `git status --short`, `git branch --show-current`, `git worktree list`; đọc `tasks.md`, `evals.md`, `handoff.md` của workstream liên quan. Giữ nguyên thay đổi của người khác và file chưa theo dõi; xem [README](README.md#tiếp-tục-một-phiên-agent) để chọn lệnh kiểm.

- Mỗi thay đổi bắt đầu từ intent, acceptance criteria, plan và evals của workstream. Nếu thiếu quyết định ảnh hưởng API, dữ liệu, ngữ nghĩa hoặc quyền, ghi câu hỏi vào workstream và đề xuất ADR trước khi code phần phụ thuộc.
- Stack đã chốt trong [ADR 0001](docs/adr/0001-stack-and-platform.md): Java Spring Boot, ReactJS web responsive/PWA, PostgreSQL, Docker. Duy trì ranh giới modular monolith: API → Application → Domain; Infrastructure → Application/Domain. Không để Domain phụ thuộc framework.
- Giữ nguyên bất biến nội dung không có bản dịch tiếng Việt trong luồng học; cặp học theo sense và revision.
- Trước khi code hoạt động học, thiết kế prototype cho một hành trình P1 và chốt contract của activity/assessment tương ứng; không mock toàn bộ N5–N1 rồi mới code.
- Khi thiết kế hoặc sửa UI/UX, đọc [hướng dẫn UI/UX cho Codex](docs/uiux/ai-uiux-guide.md); nêu brief, state inventory, design tokens/component và kiểm tra screenshot, accessibility trước khi đánh dấu Done.
- Với thay đổi API/schema, cập nhật migration, OpenAPI, client DTO, test và đặc tả trong cùng PR.
- Với review, bắt buộc kiểm tra idempotency, baseVersion, ownership và transaction rollback bằng PostgreSQL thật.
- Không đánh dấu task hoàn tất chỉ vì agent đã viết code. Chạy các lệnh kiểm chứng có sẵn; ghi rõ lệnh, kết quả và giới hạn trong PR.
- Không đưa secret, access token, refresh token hoặc dữ liệu cá nhân vào commit/log/test fixture.
- Chạy `node --test evals/check-repo-secrets.test.mjs` và `node evals/check-repo-secrets.mjs` khi sửa gate; gate chỉ quét file Git đang theo dõi và không thay thế review bảo mật.
- Không tự deploy production, cấp quyền Admin, xóa dữ liệu hoặc đổi ngữ nghĩa nội dung đã xuất bản. Các hành động này cần người chịu trách nhiệm phê duyệt theo [operating-model.md](docs/adlc/operating-model.md).
