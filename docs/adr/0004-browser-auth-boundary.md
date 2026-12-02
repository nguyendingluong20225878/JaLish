# ADR 0004 — Xác thực browser cho JaLish

- Ngày: 01/12/2026
- Trạng thái: Accepted cho contract E1 browser theo ủy quyền của chủ dự án ngày 01/12/2026; implementation và security review vẫn chưa đạt
- Phạm vi: React web/PWA và CMS cùng origin qua reverse proxy; native/CLI và email production là quyết định sau
- Nguồn nội bộ: [system spec §5, §7–8, §12](../spec/system-spec.md), [ADR 0001](0001-stack-and-platform.md), [operating model](../adlc/operating-model.md)

## Vấn đề

System spec §7 từng ghi login/refresh trả `refreshToken` trong JSON; §8 yêu cầu browser giữ refresh token trong cookie `HttpOnly Secure SameSite=Lax`. Việc chọn cả hai làm lộ cùng một credential qua hai đường. Outbox email cũng cần giao link xác minh mà database không giữ token thô.

## Quyết định

1. **Một contract browser.** Web và API dùng cùng origin qua reverse proxy. `POST /auth/login` trả JSON `{accessToken,expiresIn}` và `Set-Cookie` refresh; `POST /auth/refresh` đọc refresh cookie, trả access token mới và xoay cookie; `POST /auth/logout` thu hồi session/family rồi xóa cookie. Không có `refreshToken` trong JSON, localStorage, sessionStorage, IndexedDB hoặc URL. React chỉ giữ access token trong bộ nhớ; reload trang gọi refresh để lấy access token mới. Không hỗ trợ refresh qua body cho native/CLI ở E1.
2. **Cookie và CSRF.** Refresh cookie host-only (không có `Domain`), `HttpOnly; Secure; SameSite=Lax; Path=/api/v1/auth`, TTL tối đa 30 ngày. Browser gửi `X-XSRF-TOKEN` trên mọi POST/PUT/PATCH/DELETE, gồm register, login, refresh và logout. Spring Security dùng `CookieCsrfTokenRepository` cùng SPA request handler theo tài liệu Spring; cookie CSRF đọc được bằng JavaScript và không chứa credential. `GET /auth/csrf` cấp token ban đầu; phát token mới sau login/logout. Thiếu hoặc sai CSRF trả 403. CORS production chỉ cho origin cấu hình rõ; cùng origin là mặc định. Profile `local` trên `localhost` mới được tắt cờ `Secure` để chạy Compose HTTP, không dùng profile này khi triển khai HTTPS.
3. **Access JWT.** Spring Security phát và xác minh JWT RS256 bằng khóa có `kid`; private key lấy từ secret ngoài repo, public key dùng để xác minh. Claims bắt buộc: `iss`, `aud`, `sub` UUID, `iat`, `nbf`, `exp`, `jti`; TTL 15 phút, clock skew tối đa 60 giây. Không tự viết parser hoặc thuật toán ký. JWT xác nhận danh tính; account disabled và quyền Editor/Publisher/Admin được kiểm tra lại từ DB ở route được bảo vệ để thu hồi quyền có hiệu lực ngay. Ownership lấy từ `sub`, không nhận `userId` từ body/query.
4. **Password và đăng ký.** `PasswordEncoder` của Spring với `DelegatingPasswordEncoder` và bcrypt; đo/tinh chỉnh cost trước production. Password dài 12–128 ký tự, không trim. Tạo user Learner chưa xác minh, profile và outbox trong một transaction. `POST /auth/register`, resend và forgot-password trả `202` với trạng thái chung dù email đã tồn tại; không trả `userId` hoặc `EMAIL_EXISTS` để giảm dò tài khoản. Login chỉ cấp token sau email verification; email hoặc password sai trả 401 chung, đúng password nhưng chưa xác minh trả 403. Với email không tồn tại vẫn chạy kiểm password giả để giảm chênh lệch thời gian. Rate limit theo system spec §8, trả 429 kèm `Retry-After`.
5. **Token dùng một lần và outbox.** Verification/reset token dùng CSPRNG 32 byte; DB chỉ lưu SHA-256 hash, purpose, expiry, consumed_at. Verification TTL 24 giờ; reset TTL 30 phút. Outbox trong cùng transaction giữ `{tokenId,userId,keyId,nonce,ciphertext}`: token thô được mã hóa bằng AES-256-GCM với nonce riêng cho từng message, khóa nằm ngoài repo/DB và có `keyId` để xoay. Worker lấy email từ `app_users`, giải mã trong bộ nhớ, tạo link từ public origin cấu hình, gửi qua Mailpit local; retry hữu hạn và không log token/link/ciphertext. Sau gửi thành công, xóa ciphertext khỏi payload, giữ metadata để audit. Provider production và nơi giữ key production phải được chốt trước rollout; local dùng secret không commit.

   Link local đặt token trong URL fragment (`/verify#token=...`); fragment không được gửi trong request HTML tới proxy. React xóa fragment trước khi gọi API verify bằng POST. Đây là chi tiết contract của 004 để tránh access log chứa token.
6. **Refresh rotation và thu hồi.** Refresh token sinh ngẫu nhiên ≥256 bit; DB chỉ lưu SHA-256 hash, family và thời hạn 30 ngày. Mỗi refresh khóa row trong PostgreSQL, consume token cũ và tạo token mới trong cùng transaction. Dùng lại token đã consume thu hồi toàn family và ghi security event. Logout thu hồi session/family; đổi mật khẩu hoặc disable user thu hồi mọi family. Client gom các refresh đồng thời trong một tab; refresh đồng thời ở nhiều tab có thể khiến family bị thu hồi và cần login lại. Đây là tradeoff được kiểm thử, không che bằng grace period ngầm.
7. **Ranh giới quyền và demo.** Self-register chỉ nhận Learner; client không được gửi role và không có endpoint tự nâng quyền. Cấp Editor/Publisher/Admin là luồng quản trị có audit riêng, ngoài E1 đầu tiên; không tự tạo Admin. `/api/v1/demo/**` chỉ dùng local profile, không là bằng chứng Auth production. Auth API dùng Problem Details và `Cache-Control: no-store`; trang verify/reset có `Referrer-Policy: no-referrer`. Không log password, access/refresh token, verification/reset link hoặc email cá nhân.

## Lý do và hệ quả

Cookie HttpOnly giữ refresh secret khỏi JavaScript; access token trong memory giảm thời gian lưu lộ khi reload. `SameSite=Lax` là lớp hỗ trợ, CSRF token vẫn bắt buộc vì browser tự gửi cookie. Cùng origin giảm cấu hình CORS và cookie. Outbox mã hóa cho phép retry email sau DB commit mà không lưu token thô. Đổi lại, worker cần quản lý khóa và refresh nhiều tab có thể phải đăng nhập lại. Access token trong JavaScript vẫn có rủi ro XSS; CSP, encode output và kiểm tra dependency là gate bảo mật.

Không chọn refresh token trong JSON/localStorage vì token sống dài sẽ dễ bị lấy qua XSS. Không chọn gửi email trực tiếp trong transaction vì lỗi email sẽ phá giao dịch đăng ký và retry khó xác định. Không dùng server session thay JWT ở E1 vì system spec đã chốt JWT; thay đổi đó cần ADR khác.

## Kiểm chứng và rollback

- PostgreSQL integration: register/user/profile/outbox commit hoặc rollback cùng nhau; token hash không chứa token thô; outbox ciphertext giải mã đúng khóa và sai khóa thất bại; expiry, reuse và family revocation; hai refresh cạnh tranh chỉ một commit.
- HTTP/browser: register/login/refresh/logout với cookie và CSRF thật; cookie flags ở HTTPS profile; thiếu CSRF 403; không có refresh token trong JSON, browser storage, log hoặc OpenAPI response; 401/403/404/429, ownership và no role escalation.
- Compose Mailpit local: nhận link, verify một lần, resend/reset có giới hạn; worker retry không tạo user/token trùng. CI JDK 21, secret scan và security review độc lập theo operating model trước Done.
- Rollback ứng dụng có thể ngừng phát token mới và thu hồi refresh family; migration theo expand, không xóa user hoặc volume thật. Nếu khóa outbox mất, email pending không thể giải mã: thu hồi token cũ và cho người dùng resend bằng khóa mới, không ghi token plaintext để cứu hàng đợi.

## Quyết định tách riêng trước production

Chọn email provider, secret manager/kế hoạch xoay khóa production và quy trình cấp role có audit. Không cần các quyết định này để xây dựng và kiểm thử Auth local, nhưng không rollout trước khi chúng được chốt và review.

## Tài liệu chuẩn

- [Spring Security — CSRF cho SPA](https://docs.spring.io/spring-security/reference/6.5/servlet/exploits/csrf.html)
- [Spring Security — Password Storage](https://docs.spring.io/spring-security/reference/6.5/features/authentication/password-storage.html)
- [Spring Security — JWT Resource Server](https://docs.spring.io/spring-security/reference/6.5/servlet/oauth2/resource-server/jwt.html)
- [OWASP — Session Management](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html)
- [OWASP — Cryptographic Storage](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html)
- [OWASP — Forgot Password](https://cheatsheetseries.owasp.org/cheatsheets/Forgot_Password_Cheat_Sheet.html)
