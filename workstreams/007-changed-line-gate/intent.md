# Workstream 007 — Kiểm whitespace trên thay đổi trong CI

## Intent

Sửa gate `git diff --check` hiện chạy trên checkout sạch nên không kiểm được dòng nào. CI cần so sánh đúng phạm vi PR hoặc toàn bộ commit trong một lần push vào `main`, phát hiện trailing whitespace và conflict marker trước các job tốn thời gian.

## Acceptance criteria

- PR: so sánh base branch với HEAD của PR, dùng lịch sử Git đầy đủ; push `main`: so sánh SHA trước/sau push, gồm cả push nhiều commit.
- `git diff --check` chạy trên khoảng commit đó; lỗi trả exit khác 0, ghi vị trí và gợi ý sửa.
- Gate chạy trước backend/frontend/Compose và không chạy lặp ở frontend checkout sạch.
- Kiểm được lệnh so sánh trên branch hiện tại và một trường hợp cố tình có trailing whitespace trong repo tạm.
- Không đổi API/schema/UI hay trạng thái dữ liệu; không đụng artifact chưa theo dõi.

## Ngoài phạm vi

Không thêm formatter/linter hoặc thay đổi whitespace đã có trong các dòng không sửa. Workstream 006 vẫn cần PR, CI và review độc lập.
