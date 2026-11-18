# Hướng dẫn agent — JaLish

Đọc [intent.md](intent.md), [đặc tả](docs/spec/system-spec.md) và workstream đang làm trước khi sửa code. File này là hướng dẫn vận hành; đặc tả và ADR quyết định hành vi sản phẩm.

- Mỗi thay đổi bắt đầu từ intent, acceptance criteria, plan và evals của workstream. Nếu thiếu quyết định ảnh hưởng API, dữ liệu, ngữ nghĩa hoặc quyền, ghi câu hỏi vào workstream và đề xuất ADR trước khi code phần phụ thuộc.
- Duy trì ranh giới modular monolith: API → Application → Domain; Infrastructure → Application/Domain. Không để Domain phụ thuộc framework.
- Giữ nguyên bất biến nội dung không có bản dịch tiếng Việt trong luồng học; cặp học theo sense và revision.
- Khi thiết kế hoặc sửa UI/UX, đọc [hướng dẫn UI/UX cho Codex](docs/uiux/ai-uiux-guide.md); nêu brief, state inventory, design tokens/component và kiểm tra screenshot, accessibility trước khi đánh dấu Done.
- Với thay đổi API/schema, cập nhật migration, OpenAPI, client DTO, test và đặc tả trong cùng PR.
- Với review, bắt buộc kiểm tra idempotency, baseVersion, ownership và transaction rollback bằng PostgreSQL thật.
- Không đánh dấu task hoàn tất chỉ vì agent đã viết code. Chạy các lệnh kiểm chứng có sẵn; ghi rõ lệnh, kết quả và giới hạn trong PR.
- Không đưa secret, access token, refresh token hoặc dữ liệu cá nhân vào commit/log/test fixture.
- Không tự deploy production, cấp quyền Admin, xóa dữ liệu hoặc đổi ngữ nghĩa nội dung đã xuất bản. Các hành động này cần người chịu trách nhiệm phê duyệt theo [operating-model.md](docs/adlc/operating-model.md).
