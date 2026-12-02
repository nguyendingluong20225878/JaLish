# UI brief — account slice

Người dùng tạo tài khoản bằng email, nhận link xác minh, đăng nhập và đọc profile của chính mình. Màn account giữ một hành động rõ theo từng nút, không tự báo đã lưu nếu server chưa ACK. Màu, kiểu chữ, focus và khoảng cách dùng token hiện có trong `styles.css`; form dùng label/input/button HTML gốc.

State inventory: register pending → phản hồi 202 chung; verify pending/success/invalid/expired; login pending/401/403/429/success; profile loading/empty/onboarding pending/loaded; network error và retry. Token xác minh nằm trong fragment URL để web server không nhận token trong request path; UI xóa fragment trước khi gọi API. Access token chỉ ở module memory, refresh nằm trong HttpOnly cookie.

Trạng thái UI cần kiểm screenshot ở 320/768/1280 px, zoom 200%, bàn phím và screen reader trước khi đánh dấu T006 Done.
