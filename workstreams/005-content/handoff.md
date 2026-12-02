# Handoff — 005 Content

Ngày 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0005](../../docs/adr/0005-content-revision-boundary.md).

Đã mở workstream và thêm migration V3/V4 với ranh giới sense/pair/revision/example/source, trigger bảo vệ approved/published snapshot và guard tại approval. Local Maven 15/15, Compose JDK 21 và demo smoke pass; Flyway V1–V4 thành công trên volume cũ, còn 32 demo learner và bảng `learning_pairs` mới trống. Không nhập corpus ngoài hoặc publish học liệu.

Còn mở: 004 auth/role, API CMS/public, OpenAPI/client DTO, quy trình biên tập, danh mục giấy phép, 20 cặp được người khác duyệt và UI. ADR 0005 Proposed; E2 chưa đạt.

Nhánh `codex/004-auth-005-content`, [PR nháp #2](https://github.com/nguyendingluong20225878/JaLish/pull/2) trên nhánh nền của PR #1; [CI run 46617588436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46617588436) success 3/3 jobs. Chưa có review con người.

Bước tiếp theo: sau khi 004 cấp actor/role thật, làm T003 CMS draft → submit → approve → publish với optimistic version/transaction và test Editor không tự duyệt; sau đó T004 public chỉ đọc published.

## Cập nhật 02/12/2026

Đã code CMS draft → submit → Publisher khác creator confirm rights/approve → publish local; public search/detail chỉ current published, React CMS/public DTO và UI. PostgreSQL tests cho race/rollback/Unicode/cursor/archive filter pass, chi tiết ở `evals.md`. Publish mặc định tắt ngoài Compose/tests. Chưa Done vì ADR 0005 còn Proposed, chưa có 20 cặp được duyệt, edit/revision kế tiếp/archive workflow hoặc screenshot/accessibility/review con người.

CI của code ở commit `22ac5ae` đã xanh 3/3 jobs ([run 46836768707](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46836768707)); CMS HTTP smoke riêng, screenshot/accessibility, 20 cặp và review độc lập vẫn mở.
