# Handoff — E3

Branch `codex/014-e3-self-introduction-plan`, [PR #11 draft](https://github.com/nguyendingluong20225878/JaLish/pull/11) xếp trên PR #10. PR này chỉ chuẩn bị prototype/contract; chưa có activity code hoặc học liệu published. ADR 0006 đang Proposed, các quyết định và review độc lập còn mở. Xem `evals.md` cho lệnh và giới hạn sau khi chạy.

Đã tạo prototype dev-only bấm được, kiểm AX/keyboard và screenshot ở 320/768/1280; đã sửa ví dụ làm lộ đáp án và khóa state lab khi submit chưa xác nhận. Build/tests web đạt. Docker daemon không có nên không có Auth/PG E2E; zoom 200%, screen reader thật và kiểm người học vẫn mở. PR code đầu tiên chỉ mở sau khi ADR/content review được chốt; xem `plan.md`.

## Bổ sung 05/12/2026

Rà lại PR #11: prototype giờ hiển thị riêng `submitting`, ACK/mất ACK giả lập; retry giữ một attempt ID/đáp án, lượt mới xóa lựa chọn và tạo ID mới. Offline trước submit giữ lựa chọn. Thêm error state và copy nêu rõ mọi màn đều mô phỏng, không có Auth/content published. Ảnh mới và lệnh/exit trong `evals.md`. `npm test` 13/13, build và diff check exit 0; Docker vẫn exit 1. Không đánh dấu T001 Done vì chưa có UI reviewer, zoom 200%, screen reader hoặc thử với người học.

ADR 0006 vẫn Proposed với ba quyết định: (1) quy trình duyệt/provenance unit/activity, (2) practice attempt có tăng progress version ngay không, (3) xử lý revision thu hồi giữa GET và POST. Bảng phương án/tác động nằm trong ADR. Bước nhỏ kế tiếp là Content owner/chủ sản phẩm và Auth reviewer quyết định ADR, rồi cập nhật contract; chưa viết migration/API/activity trong PR này. PR #11 giữ draft.

CI của code commit `23c400e`: [run 47474591433](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47474591433) xanh 4/4. CI của commit tài liệu theo sau cần kiểm trên SHA mới; không dùng run này thay thế.
