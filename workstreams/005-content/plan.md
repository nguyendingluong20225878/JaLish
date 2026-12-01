# Plan — 005 Content

1. Ghi ADR 0005 và contract cho một cặp EN↔JA; xác định phụ thuộc 004 và gate quyền/nguồn trước code.
2. Migration với FK/CHECK/unique và trigger/transaction giữ published revision bất biến; PostgreSQL tests với fixture tự soạn, không import corpus ngoài.
3. API Application/Infrastructure cho draft → submit → approve → publish; ownership và role lấy từ 004, kiểm version/race/rollback.
4. Public search/detail chỉ published, Unicode/cursor và contract tests; OpenAPI/client DTO cùng PR.
5. Prototype CMS/public slice theo UI guide; screenshot/mobile/keyboard/screen reader. Sau đó thử tối thiểu 20 cặp được biên tập, không gọi pilot khi chưa có 100 cặp/3 unit đã duyệt.
6. CI JDK 21/PostgreSQL thật, secret/license scan, review ngữ nghĩa bởi người khác tác giả, handoff.

Rollback: không sửa/xóa published revision; migration expand, ngắt route mới nếu cần. Không xóa dữ liệu đã xuất bản hoặc tự deploy.
