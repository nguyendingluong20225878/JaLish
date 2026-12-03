# Handoff — Changed-line gate

Ngày 03/12/2026. Đọc [assessment](assessment.md), [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md).

Giữ job `credential-gate` hiện có, checkout đủ Git history và chạy `git diff --check` trên patch PR hoặc toàn bộ push. Bỏ step không có range ở frontend. Shell nhận event/base qua environment variables; khi thiếu base hoặc có whitespace/conflict marker, CI fail với gợi ý sửa. README dẫn đến workstream này. Không đổi Auth/Content, API/schema/UI hay dữ liệu; `apps/web/dist/` và `artifacts/` được giữ nguyên.

Local negative/positive Git fixture, staged diff check và gate 006 pass; xem số liệu trong `evals.md`. Đã stage đúng 9 file của 007; chưa có CI hoặc review độc lập cho 007, tasks giữ chưa Done.

Bước tiếp theo: kiểm staged diff, commit riêng; khi có cách tạo PR, mở PR nháp của 006 vào `codex/004-auth-005-content`, rồi PR 007 vào 006. Chạy CI trên từng commit/PR, ghi link và kết quả thực tế; review độc lập trước khi đánh dấu Done.

Branch `codex/007-whitespace-gate` đã push thành công lên origin ở commit `18f4bdd`. Chưa có CI do chưa có PR; browser host không khả dụng và GitHub connector chưa kết nối. Sau push đã sửa để giữ nguyên tên status check `credential-gate`; cần commit/push sửa này trước khi tạo PR.
