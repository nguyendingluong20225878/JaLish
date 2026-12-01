# Spec — 004 Auth browser

Nguồn: [system spec §3, §5, §7–8, §12](../../docs/spec/system-spec.md), [ADR 0004](../../docs/adr/0004-browser-auth-boundary.md). ADR còn Proposed; code phụ thuộc chỉ được xem là ứng viên local cho tới khi contract được chốt.

## Hành vi

| Bước | Thành công | Lỗi/gate |
|---|---|---|
| Register | 202 pending verification; user Learner chưa xác minh; outbox trong cùng transaction | 400 password/email, 409 email tồn tại, 429 rate limit; không log password/token |
| Verify | Token một lần (hash trong DB), 200 verified; retry cùng token có kết quả idempotent theo contract đã chốt | 400 sai, 410 hết hạn |
| Login | Chỉ verified user; access JWT 15 phút trong JSON, refresh cookie HttpOnly | 401 sai, 403 chưa verify, 429; lockout không lộ tài khoản |
| Refresh | Cookie + CSRF; consume token cũ và phát token mới atomic | 401 token sai/reused/revoked; reuse thu hồi family |
| Logout | Cookie + CSRF, thu hồi family/session, 204 | Không trả token trong body |
| GET/PUT me | JWT `sub` là user duy nhất; profile version chống ghi đè | 401 thiếu auth, 409 stale; không nhận `userId` từ body |

Refresh cookie `Secure` ở môi trường HTTPS; local localhost profile là ngoại lệ có tài liệu rõ. React giữ access trong memory. Access JWT phải kiểm issuer/audience/signature/expiry/kid, clock skew tối đa 60 giây. Không dùng plaintext token trong DB. `demo_*` có namespace riêng và chưa chuyển dữ liệu mẫu sang user thật.

## Câu hỏi cần chốt

Xem ADR 0004: contract browser cookie so với bảng API JSON, provider email production, quy trình cấp role và copy UI tài khoản. Không code phần cấp quyền/publish phụ thuộc câu trả lời.
