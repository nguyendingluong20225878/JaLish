# Handoff — 005 Content

Ngày 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0005](../../docs/adr/0005-content-revision-boundary.md).

Đã mở workstream và thêm migration V3/V4 với ranh giới sense/pair/revision/example/source, trigger bảo vệ approved/published snapshot và guard tại approval. Local Maven 15/15, Compose JDK 21 và demo smoke pass; Flyway V1–V4 thành công trên volume cũ, còn 32 demo learner và bảng `learning_pairs` mới trống. Không nhập corpus ngoài hoặc publish học liệu.

Còn mở: 004 auth/role, API CMS/public, OpenAPI/client DTO, quy trình biên tập, danh mục giấy phép, 20 cặp được người khác duyệt, UI và remote CI. ADR 0005 Proposed; E2 chưa đạt.

Bước tiếp theo: sau khi 004 cấp actor/role thật, làm T003 CMS draft → submit → approve → publish với optimistic version/transaction và test Editor không tự duyệt; sau đó T004 public chỉ đọc published.
