# Workstream 006 — Agent harness: credential gate và handoff

## Intent

Giảm rủi ro agent vô tình đưa credential vào Git và bắt đầu phiên mới từ mô tả đã cũ. Dùng gate nhỏ, có thể chạy lại tại local/CI; giữ trạng thái và bằng chứng trong workstream hiện có.

## Acceptance criteria

- Kiểm tra chỉ các file Git đang theo dõi; phát hiện file môi trường riêng, private key và một số token có định dạng nhận diện được mà không in giá trị nhạy cảm.
- Gate trả mã lỗi khác 0, nêu đường dẫn/vị trí và cách sửa; fixture giả xác nhận cả trường hợp pass và fail.
- CI chạy gate trên mỗi PR và push `main`, trước các job tốn thời gian.
- README/AGENTS chỉ đúng cách bắt đầu phiên, kiểm tra trạng thái Git, chọn workstream và ghi handoff/eval; không gọi CI cũ là bằng chứng cho working tree mới.
- Giữ nguyên Auth/Content, API/schema/UI và dữ liệu hiện có. Không đưa thư mục build/ảnh chưa theo dõi vào commit.

## Ngoài phạm vi

Không khẳng định gate này phát hiện mọi loại secret. Không thêm dịch vụ, hook chạy trên máy người dùng hoặc quyền production. Review bảo mật độc lập của 004 vẫn mở.
