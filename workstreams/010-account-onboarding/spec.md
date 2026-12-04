# Spec UI — Account profile

## Brief và luồng

Người dùng: Learner trên web responsive sau verify/login. Mục tiêu: lưu lựa chọn học đủ rõ để tiếp tục onboarding. Cảm giác: điềm tĩnh, biểu mẫu dễ đọc; dùng token/component của `workspace.css`. Account screen giữ auth controls hiện có, thêm một thẻ profile có action chính **Save profile**. Chọn EN←JA chỉ lưu hướng mong muốn; chương trình đầy đủ vẫn chưa mở.

Flow: sign in → `GET /users/me` → profile form → chọn direction, level EN, level JA, timezone, goal → Save → 200 profile mới và version mới → xác nhận. Không có profile/auth: form không hiển thị. Không đoán rằng request mạng lỗi đã thất bại: khóa save và yêu cầu Reload profile. 409: giữ draft để người dùng nhìn, yêu cầu Reload trước khi thử lại; reload có chủ ý sẽ thay draft bằng giá trị server.

Password trong input được xóa sau register/login thành công và khi bấm sign out, kể cả khi server không xác nhận logout; profile nhạy cảm cũng ẩn trong trường hợp đó. Thông báo logout thất bại không khẳng định server đã thu hồi refresh session.
Sau khi đăng nhập, ẩn form password/Register/Sign in và chỉ hiện profile cùng Sign out. Khi logout lỗi, ẩn profile và hiện lại form đăng nhập trống.

## State inventory

| State | UI/action |
|---|---|
| Onboarding chưa hoàn tất | Default EN→JA; hai level `null`; timezone từ trình duyệt hoặc `UTC`; goal 15; nhãn chưa lưu. |
| Đã lưu | Prefill từ response, version hiện rõ; save có thông báo xác nhận sau ACK. |
| Saving | Trường nhập và nút save/reload disabled, trạng thái có thể đọc; draft không bị sửa trong lúc chờ ACK. |
| Validation | Goal 5–120 số nguyên, timezone IANA được server kiểm; field có label, lỗi giải thích. |
| 409 stale | Giữ draft, chặn save; nút Reload profile, không tự ghi đè. |
| Network/uncertain | Không khẳng định đã lưu; chặn save đến khi reload xác nhận version. |
| Reload failure | Giữ draft và trạng thái chặn; cho thử Reload lại. |

## Design contract

Native fieldset/radio/select/input/button và focus token `--focus` hiện có. Dùng `--paper`, `--line`, `--green`, `--ink`, spacing và card của workspace; không thêm hệ token mới. Ở 320/768/1280 px và text scale 200%, form phải wrap, không cắt label/action. Trạng thái không chỉ dựa màu. Không có nội dung học bằng tiếng Việt trong form này; copy tài khoản/vận hành được phép.
