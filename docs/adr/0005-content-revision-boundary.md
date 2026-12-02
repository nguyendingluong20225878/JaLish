# ADR 0005 — Revision và publish của cặp nghĩa

- Ngày: 01/12/2026
- Trạng thái: Proposed cho workstream 005; chưa publish học liệu thật
- Nguồn: [product learning spec §4, §7](../spec/product-learning-spec.md), [system spec §3, §7–8](../spec/system-spec.md)

## Vấn đề

System spec mô tả `lessons` đời đầu; product spec v1.1 bổ sung program/unit/activity và yêu cầu revision bất biến. Local demo dùng bảng `demo_*` với học liệu mẫu, không phải CMS được duyệt. Cần một đường đi dữ liệu thật nhỏ trước khi làm toàn bộ N5.

## Đề xuất

1. 005 bắt đầu bằng một cặp EN sense ↔ JA sense có ngữ cảnh, reading, ví dụ, source/license. API public chỉ đọc revision `published`; draft/in_review/approved không xuất hiện trong search, detail hoặc cache.
2. Editor tạo/sửa draft và submit; Publisher khác `created_by` approve/publish. Role lấy từ 004, không nhận actor ID từ body. Chưa có endpoint cấp role trong 005.
3. Published revision bất biến. Sửa chữ/ví dụ tạo revision mới cùng pair ID; đổi nghĩa hoặc đáp án đúng tạo pair ID mới và archive pair cũ. Không tự đổi schedule của người học. Hành động publish/archival dữ liệu thật cần người chịu trách nhiệm phê duyệt theo operating model.
4. Chưa nhập dữ liệu ngoài. Test dùng fixture EN/JA tự soạn, gắn `source=original_test_fixture` và không gắn nhãn published học liệu chính thức. Pilot cần tối thiểu 20 cặp được biên tập để thử luồng dọc, 100 cho P1, 500 cho P2 theo đặc tả.
5. Unit/activity/assessment contract được mở ở workstream sau; 005 không giả một khóa N5 hoàn chỉnh. Bảng `demo_*` vẫn là local sample riêng.

Implementation local của 005 khóa publish bằng cấu hình `JALISH_CONTENT_LOCAL_PUBLISH_ENABLED` mặc định false; Compose/tests mới bật. Quy tắc danh mục license và cấp role production vẫn là câu hỏi mở, nên route này chưa được bật trong production.

## Câu hỏi trước khi publish học liệu thật

- Danh mục license/provenance được chấp nhận và người chịu trách nhiệm xác minh quyền sử dụng/attribution là ai?
- Quy trình phân công Editor/Publisher và xử lý thu hồi cặp đã xuất bản sẽ được vận hành thế nào?
- Mức dữ liệu đầu tiên cho review con người là 20 cặp tự biên soạn; chưa có bộ này trong repo.
