# Spec — 004 Auth browser

Nguồn: [system spec §3, §5, §7–8, §12](../../docs/spec/system-spec.md), [ADR 0004](../../docs/adr/0004-browser-auth-boundary.md). ADR đã chốt contract browser cho E1 local; feature vẫn cần implementation, eval và security review.

## Hành vi

| Bước | Thành công | Lỗi/gate |
|---|---|---|
| Register | 202 trạng thái chung; user Learner chưa xác minh; outbox trong cùng transaction | 400 password/email, 403 CSRF, 429 rate limit; không lộ email tồn tại hoặc log password/token |
| Verify | Token một lần (hash trong DB), 200 verified; retry cùng token có kết quả idempotent theo contract đã chốt | 400 sai, 410 hết hạn |
| Login | Chỉ verified user; access JWT 15 phút trong JSON, refresh cookie HttpOnly | 401 sai, 403 chưa verify/CSRF, 429; lockout không lộ tài khoản |
| Refresh | Cookie + CSRF; consume token cũ và phát token mới atomic | 401 token sai/reused/revoked; reuse thu hồi family |
| Logout | Cookie + CSRF, thu hồi family/session, 204 | Không trả token trong body |
| GET/PUT me | JWT `sub` là user duy nhất; profile version chống ghi đè | 401 thiếu auth, 409 stale; không nhận `userId` từ body |

Refresh cookie `Secure` ở môi trường HTTPS; local localhost profile là ngoại lệ có tài liệu rõ. `GET /auth/csrf` cấp CSRF trước write; React giữ access trong memory. Access JWT phải kiểm issuer/audience/signature/expiry/kid, clock skew tối đa 60 giây. Verification/reset token mã hóa AES-256-GCM trong outbox, DB token table chỉ có hash; khóa ngoài repo/DB. `demo_*` có namespace riêng và chưa chuyển dữ liệu mẫu sang user thật.

## Contract API đã triển khai trong lát cắt local

Prefix `/api/v1`. `GET /auth/csrf` trả `{token}` và cookie `XSRF-TOKEN`; mọi write gửi cùng giá trị trong `X-XSRF-TOKEN`. `POST /auth/register` nhận `{email,password}`, trả 202 `{status:"accepted"}`; `POST /auth/resend-verification` nhận `{email}`, trả cùng 202. Worker gửi `/verify#token=...` qua Mailpit; React xóa fragment và `POST /auth/verify` nhận `{token}`, trả `{status:"verified"}`. `POST /auth/login` và `/auth/refresh` trả `{accessToken,expiresIn}` và đặt `jalish_refresh` HttpOnly; `/auth/logout` trả 204 và xóa cookie. `GET/PUT /users/me` cần Bearer JWT; PUT nhận `knownLanguage,targetLanguage,englishLevel,japaneseLevel,timezone,dailyGoalMinutes,version`, trả profile version mới hoặc 409. `englishLevel` và `japaneseLevel` nhận enum tương ứng hoặc JSON `null` khi chưa biết; timezone dùng tên IANA. Springdoc `/v3/api-docs` là OpenAPI thực thi; web DTO ở `apps/web/src/features/auth`.

Local Compose yêu cầu `JALISH_OUTBOX_KEY` 32 byte base64 nằm trong `infra/.env` không commit. JWT local sinh RSA trong tiến trình; production cần file private/public key ngoài repo và issuer/key-id ổn định. Không có endpoint reset password trong lát cắt này; ADR 0004 có quy tắc token reset nhưng chưa triển khai nên E1 vẫn mở.

## Quyết định cần chốt trước production

Xem ADR 0004: provider email và secret manager production, quy trình cấp role. Không code phần cấp quyền/publish hoặc rollout phụ thuộc các quyết định này. Copy UI tài khoản dùng tiếng Việt theo intent; kiểm theo UI guide khi làm T006.
