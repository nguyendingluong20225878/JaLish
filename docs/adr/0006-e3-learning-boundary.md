# ADR 0006 — Ranh giới unit/activity/attempt E3

- Ngày: 04/12/2026
- Trạng thái: Proposed; cần chủ sản phẩm, Content và Auth reviewer quyết định trước API/schema E3

## Vấn đề

Auth/profile và Content pair revisions đã có đường thật; unit/attempt hiện chỉ ở demo cookie và `demo_*`. Product spec đòi unit/activity revision, nguồn/giấy phép, duyệt độc lập, đáp án ẩn trước submit và attempt idempotent. Ghép thẳng demo với Auth sẽ làm mẫu chưa duyệt trông như học liệu chính thức.

## Phương án đề xuất

Tạo namespace/bảng learning riêng, learner lấy từ Auth principal. Unit revision published trỏ activity revision published; activity snapshot trỏ chính xác `pair_revision_id` published cùng source/license/attribution của prompt, options, distractor và explanation. Publish do Publisher khác creator sau review, cùng guard nguyên tử; GET learner chỉ thấy published. Attempt giữ revision snapshot và response replay; `baseVersion` kiểm progress khi tạo attempt mới. Demo giữ nguyên và không migrate dữ liệu demo sang learner.

Đổi pair revision không thay unit revision đã published: biên tập activity revision mới rồi unit revision mới, duyệt/publish; attempt cũ vẫn theo snapshot. Thu hồi trước submit trả 410 và không ghi tiến độ; attempt đã commit replay được. Rollback code giữ bảng additive, không sửa attempt đã ghi.

## Lựa chọn cần xác nhận

1. Có chấp nhận Content CMS hiện tại mở rộng để duyệt unit/activity/distractor/explanation cùng provenance, hay cần quy trình biên tập riêng? Ai là người duyệt học liệu đầu tiên và danh mục license nào được phép?
2. Một MCQ practice được tính vào progress theo `baseVersion` ngay khi ACK, hay chỉ là attempt lưu riêng đến khi hoàn tất unit? Đề xuất một version tăng cho mỗi attempt mới; không gọi là unit complete.
3. Khi revision bị thu hồi sau learner GET nhưng trước POST, trả 410 và làm lại theo revision mới có đúng kỳ vọng? Không tự đổi đáp án giữa phiên.

Sau quyết định, cập nhật `workstreams/011-e3-self-introduction/spec.md`, OpenAPI/client DTO/migration/tests cùng PR code. Không xem Proposed là chấp thuận publish hoặc đổi API.
