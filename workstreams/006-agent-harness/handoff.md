# Handoff — Agent harness

Ngày 02/12/2026. Đọc [assessment](assessment.md), [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md) và [evals](evals.md).

Đã thêm credential gate dùng Node/Git tracked files, bốn fixture kiểm phát hiện và không lộ giá trị, CI job chạy trước backend/frontend/Compose, cùng hướng dẫn bắt đầu phiên trong `AGENTS.md`/`README.md`. `evals/README.md` đã được sửa để phản ánh scripts đang có. Không đổi Auth/Content, API/schema/UI hay dữ liệu.

Local gate, `git diff --check` và staged diff check exit 0; xem số liệu tại `evals.md`. Đã tạo branch riêng `codex/006-agent-harness` từ `968126e` và stage đúng 13 file của workstream. `apps/web/dist/` và `artifacts/` vốn chưa theo dõi được giữ nguyên. Chưa có CI cho commit chứa thay đổi này, chưa có review độc lập; T001–T004 giữ chưa Done.

Bước tiếp theo: review diff của 006, stage đúng file 006/gate/tài liệu/CI, chạy `git diff --cached --check` và gate sau khi stage, mở PR/CI trên commit mới. Chỉ sau CI và review mới cập nhật task status. Các gate screenshot, screen reader, review bảo mật và nội dung của 004/005 giữ ở workstream đó.
