# Handoff — Changed-line gate

Ngày 03/12/2026. Đọc [assessment](assessment.md), [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md).

Giữ job `credential-gate` hiện có, checkout đủ Git history và chạy `git diff --check` trên patch PR hoặc toàn bộ push. Bỏ step không có range ở frontend. Shell nhận event/base qua environment variables; khi thiếu base hoặc có whitespace/conflict marker, CI fail với gợi ý sửa. README dẫn đến workstream này. Không đổi Auth/Content, API/schema/UI hay dữ liệu; `apps/web/dist/` và `artifacts/` được giữ nguyên.

Local negative/positive Git fixture, staged diff check và gate 006 pass; xem số liệu trong `evals.md`. Đã stage đúng 9 file của 007; chưa có CI hoặc review độc lập cho 007, tasks giữ chưa Done.

Bước tiếp theo: xác nhận CI/merge của [PR #4](https://github.com/nguyendingluong20225878/JaLish/pull/4) trên base 006 cập nhật và commit tài liệu cuối, rồi lấy review diff độc lập. Chỉ sau CI và review mới đánh dấu Done.

Branch `codex/007-whitespace-gate` đã push thành công lên origin ở commit `18f4bdd`, tiếp theo là sửa giữ nguyên tên status check `credential-gate` ở `361b502`. Chưa có CI do chưa có PR; browser host không khả dụng và GitHub connector chưa kết nối.

## Cập nhật 04/12/2026

Đã tạo [PR nháp #4](https://github.com/nguyendingluong20225878/JaLish/pull/4) vào `codex/006-agent-harness` bằng GitHub REST API. [CI run 47160362272](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47160362272) trên `ea35553` success 4/4 job; xem `evals.md`. Base 006 nhận thêm commit tài liệu, nên cần xác nhận lại merge/CI sau cập nhật. Review độc lập vẫn mở, không đánh dấu Done.
