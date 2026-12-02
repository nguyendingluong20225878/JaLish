# Spec — 005 Content revision

Nguồn: [product learning spec §4, §7](../../docs/spec/product-learning-spec.md), [system spec §3, §7–8](../../docs/spec/system-spec.md), [ADR 0005](../../docs/adr/0005-content-revision-boundary.md). Phần 005 phụ thuộc 004 cho actor và role; ADR còn Proposed.

## Đường đi một cặp

1. Editor được phân công tạo EN sense, JA sense và một pair draft với context EN/JA, reading, ít nhất một ví dụ, URL/tác giả/phiên bản/giấy phép hoặc provenance `original` có người chịu trách nhiệm. Dữ liệu thiếu nguồn không được submit.
2. Editor submit version hiện tại; Publisher khác `created_by` review ngữ nghĩa và provenance, approve rồi publish. Mỗi write kiểm version và quyền từ JWT; không nhận `createdBy`/`reviewedBy` từ body. Không có endpoint tự cấp quyền.
3. Publish tạo snapshot revision bất biến; public `GET /vocabulary` và `GET /pairs/{id}` chỉ đọc current published revision. `GET` không lộ draft/answer. Thay đổi chữ/ví dụ tạo revision mới cùng pair ID; đổi nghĩa dùng pair mới và archive cũ sau quyết định có trách nhiệm.
4. Archive loại khỏi search/sync; schedule người học giữ lịch sử và không bị tự chuyển. API public xử lý 404/410 theo contract. Dữ liệu mẫu `demo_*` không được trả như published content.

## Chưa quyết định

Danh mục license được phép, quy trình phân công Editor/Publisher, dữ liệu EN/JA đầu tiên do người nào duyệt và contract unit/activity tiếp theo. Xem ADR 0005. Phần publish dữ liệu thật chờ các quyết định này.

## Contract API local đã triển khai

Prefix `/api/v1`. Editor tạo `POST /cms/pairs` với hai sense, context EN/JA, reading, ví dụ và source; response `{pairId,revisionId,status,version}`. `GET /cms/revisions/{id}` cho creator Editor hoặc Publisher xem snapshot và provenance. `POST /cms/revisions/{id}/submit` nhận `{version}`; Publisher khác creator gọi `/approve` với `{version,rightsConfirmed:true}`, sau đó `/publish` với `{version}`. Actor lấy từ JWT/DB role. Mọi write cần CSRF; version cũ trả 409. `GET /vocabulary?query=&cursor=&limit=` và `GET /pairs/{id}` chỉ đọc revision published của pair chưa archived; draft/approved trả 404 ở detail và vắng mặt trong search. DTO web ở `apps/web/src/features/content`.

`JALISH_CONTENT_LOCAL_PUBLISH_ENABLED` mặc định false; Compose local và tests bật để dùng fixture tự soạn. Chưa có endpoint cấp role, sửa draft, tạo revision kế tiếp hoặc archive. Quyền publish thật cần chốt ADR 0005, review nội dung và cấu hình production riêng.
