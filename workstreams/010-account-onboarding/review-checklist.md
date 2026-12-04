# Review độc lập — Account onboarding PR #10

Chưa có reviewer độc lập ký duyệt. Dùng dữ liệu thử an toàn trên local/staging; không dùng tài khoản hay secret thật trong ảnh/log.

## Auth/API reviewer

- [ ] Docker/PostgreSQL thật: register → verify → login → GET/PUT `/users/me`; profile mới và đã lưu, hai level `null`/độc lập, direction, timezone, goal đúng DB và contract.
- [ ] 409 version cũ không ghi đè; mạng mất ACK không báo đã lưu, retry/reload xử lý trạng thái server; 401 refresh và logout lỗi không lộ profile/password.
- [ ] So OpenAPI/client DTO với request/response/error; xác nhận không đổi quyền và không lọt PII/secret trong log.

## UI reviewer

- [ ] Xem ảnh fixture `artifacts/pr10-ui/` và kiểm lại với Auth thật ở 320/768/1280 CSS px, zoom/text scale 200%, bàn phím Tab/Enter/Space, focus và thông báo status/alert.
- [ ] Dùng screen reader thực để đọc nhãn, nhóm radio, kết quả save/stale/network và điều hướng sau logout lỗi.
- [ ] Đánh giá copy hướng học và mức tự khai báo; không nhầm ACK fixture với server ACK.

## Bằng chứng cần ghi

Ghi reviewer, ngày, môi trường, commit SHA, lệnh/exit, ảnh và lỗi còn mở vào `evals.md`. Chỉ cập nhật T003/T004 và trạng thái PR sau khi thực chạy; không tự ghi review đã đạt.
