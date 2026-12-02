# Workstream 005 — Cặp nghĩa có duyệt và public read

## Intent

Tạo một lát cắt nội dung thật: Editor tạo cặp nghĩa EN↔JA trong ngữ cảnh, Publisher khác người tạo duyệt/publish revision, Learner chỉ tìm và đọc bản đã xuất bản. Không biến fixture demo thành học liệu chính thức.

## Acceptance criteria của lát cắt đầu

- ADR 0005 chốt pair/sense/revision, nguồn và quyền; không dùng tiếng Việt trong học liệu.
- PostgreSQL có FK/CHECK/unique/version cho sense, pair, revision, example và provenance; published revision bất biến, không sửa ngữ nghĩa tại chỗ.
- Auth 004 cấp danh tính và role thật; Editor không tự approve/publish, Publisher không duyệt bản mình tạo; test 401/403/IDOR và rollback trên PostgreSQL thật.
- Public search/detail chỉ trả revision published; draft/in_review/approved/archived không lộ qua API/cache. Search giữ nhiều sense/pair theo một term, cursor/limit và Unicode EN/JA.
- OpenAPI, React CMS/public DTO, test và migration cập nhật cùng PR; kiểm screenshot/accessibility nếu sửa UI.
- Không publish học liệu thật khi chưa có người duyệt khác và provenance/license được xác nhận.

## Ngoài phạm vi

Chưa làm đủ 100/500 cặp, toàn bộ N5, unit/activity/assessment, import dữ liệu ngoài hoặc cấp role. Không deploy production.
