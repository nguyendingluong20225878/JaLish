# ADR 0004 — Ranh giới xác thực cho browser

- Ngày: 01/12/2026
- Trạng thái: Proposed cho workstream 004; chưa dùng production
- Nguồn: [system spec §7–8](../spec/system-spec.md), [ADR 0001](0001-stack-and-platform.md)

## Vấn đề

Bảng API §7 ghi `/auth/login` và `/auth/refresh` trả `refreshToken` trong JSON, còn §8 yêu cầu browser giữ refresh token trong cookie `HttpOnly Secure SameSite=Lax`, access token chỉ ở bộ nhớ và CSRF cho mọi write dùng cookie. Hai cách này cho browser contract khác nhau.

## Đề xuất

1. Browser same-origin nhận access token và `expiresIn` trong JSON; refresh token chỉ qua cookie `HttpOnly Secure SameSite=Lax`, không có trong JSON, localStorage hoặc IndexedDB. `/auth/refresh` và `/auth/logout` đọc cookie. Client không nhận user ID làm tham số cho dữ liệu cá nhân.
2. Spring Security kiểm JWT `iss`, `aud`, `exp`, `nbf`, chữ ký và `kid`; khóa ký lấy từ secret ngoài repo. Access TTL 15 phút, refresh ngẫu nhiên ≥256 bit, DB chỉ lưu hash, TTL 30 ngày; refresh rotation trong một transaction, reuse thu hồi family.
3. CSRF token cho write dùng cookie, kể cả refresh/logout; React gửi token ở header. CORS chỉ cho origin được cấu hình. Với local Compose HTTP, cookie `Secure` chỉ được nới bằng profile local rõ ràng; không dùng cấu hình này ngoài localhost.
4. Đăng ký chỉ tạo Learner chưa xác minh; Editor/Publisher/Admin không thể tự đăng ký hay tự nâng quyền. E1 không tự cấp Admin. Email local qua Mailpit/outbox; provider production là quyết định riêng trước rollout.
5. API demo `/api/v1/demo/**` giữ chế độ local riêng, không được coi là auth production. Contract xác thực thật có Problem Details, không dùng JSON lỗi demo.

## Câu hỏi trước khi chốt contract ngoài local

- Có cần hỗ trợ native/CLI nhận refresh token qua body riêng không? Đề xuất chưa hỗ trợ trong E1 browser.
- Ai là người phụ trách quy trình cấp Editor/Publisher và lựa chọn email provider production? Không tự cấp quyền hoặc cấu hình provider production trong workstream này.
- Outbox sẽ chuyển verification link mà không lưu token thô thế nào (mã hóa payload bằng khóa ngoài repo hoặc cơ chế tương đương)? Migration chỉ tạo bảng; chưa ghi token vào outbox khi quyết định này còn mở.
- Ngôn ngữ copy màn hình tài khoản chưa được chốt trong product spec; backend error code ổn định, chưa code UI copy cuối cùng.

Tham khảo triển khai: [Spring Security CSRF cho SPA](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html), [JWT Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).
