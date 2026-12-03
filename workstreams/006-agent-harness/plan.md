# Plan

1. Ghi assessment dựa trên Git, workflow và scripts hiện tại.
2. Thêm gate Node dùng Git tracked files; bài kiểm tra dùng chuỗi giả và xác nhận không lộ giá trị trong thông báo.
3. Nối gate vào CI, cập nhật README/AGENTS/evals để agent mới chọn đúng context và phân biệt commit với working tree.
4. Chạy bài kiểm tra gate, scan repo hiện tại, kiểm diff; ghi exit code và giới hạn trong `evals.md`.

Rollback: hoàn nguyên file 006, script, CI và các sửa tài liệu. Không có migration, API hay dữ liệu cần rollback.
