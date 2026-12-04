# Evals — Review và tín hiệu vận hành

## Review PR #1–#7 — phạm vi kiểm ban đầu 04/12/2026

Tất cả PR đang Draft theo chuỗi base #1→#7; GitHub Actions mới nhất của từng head báo success, nhưng không có review độc lập. `git diff --check` trên từng range #1–#7 exit 0. Rà soát tập trung vào contract, test PostgreSQL thật, ownership, idempotency, baseVersion, rollback và gate mới; chưa phải audit bảo mật/UX toàn diện.

| PR | Kết quả review có phạm vi | Còn mở |
|---|---|---|
| #1 Foundation/demo/outage | `DemoSlicePostgresTest` kiểm duplicate attempt/review, stale version, learner ownership, concurrent review và DB rollback; CI gồm backend/frontend/Compose. | Prototype chưa có người học mục tiêu review, Foundation thiếu worker độc lập/log structured. |
| #2 Auth/Content | PostgreSQL tests kiểm refresh reuse, outbox rollback, CMS publisher khác creator, publish race/rollback và public không lộ draft. | Profile cho phép level/timezone ngoài contract; chủ sản phẩm đã chọn `null` cho trình độ chưa biết (04/12/2026), cần sửa ở lát cắt sau. Worker thiếu tín hiệu lỗi email (lát cắt 008 xử lý). Security review, UI accessibility và ADR 0005 còn mở. |
| #3 Credential gate | Fixture 5/5, scanner quét tracked files và không in giá trị; CI success. | Không quét untracked/history hoặc thay review bảo mật. |
| #4 Changed-line gate | `git diff --check` trên PR/push range và negative fixture; CI success. | Không phải formatter/linter đầy đủ. |
| #5 Foundation evidence | Tài liệu phân biệt gate đã chạy và contract E0 còn thiếu; CI success. | E0 chưa Done. |
| #6 Compose env | Missing key bị chặn, key giả được nhận; CI success. | Chỉ kiểm interpolation, chưa kiểm mọi startup env. |
| #7 Migration restart | Embedded PostgreSQL fresh migration + CI restart API trên database runner; CI success. | Không kiểm backup/restore hoặc migration lỗi nửa chừng. |

## Evals cho lát cắt 008 — trước khi code

- MockMvc: lỗi demo/Auth/Content có `X-Request-Id` UUID; error JSON dùng cùng ID. Security 401 cũng có header. Hai request có ID khác nhau.
- Test worker log: với exception chứa email/token fixture, log chỉ có message ID, attempt và tên lớp; attempt 1 WARN, attempt 5 ERROR; không chứa exception message.
- Config test hoặc Compose log: một dòng application log parse được JSON, có tên service và `requestId` cho request có log. Không in payload/PII trong log do code mới tạo.
- Maven PostgreSQL, secret scanner và CI 4 job trên SHA mới. Ghi lệnh, exit code, run và giới hạn sau khi chạy.

## Kết quả trên working tree 04/12/2026

| Lệnh / kiểm tra | Exit | Kết quả |
|---|---:|---|
| `mvn -B '-Dtest=DemoSlicePostgresTest,VerificationMailWorkerLogTest' test -q` | 0 | Test request ID và log worker cùng các case PostgreSQL liên quan đạt. Lần chạy đầu bị lỗi compile do thiếu import `List`, đã sửa rồi chạy lại. |
| `mvn -B test -q` | 0 | 5 Surefire reports, 24 tests, 0 failure/error; embedded PostgreSQL thật. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | Fixture của scanner đạt. |
| `node evals/check-repo-secrets.mjs` | 0 | Scanner tracked files đạt; không bao gồm untracked/history. |
| PowerShell parser cho `evals/check-structured-logs.ps1` | 0 | 0 parse error; chưa kiểm runtime Compose trên máy này. |
| `git diff --check` | 0 | Không có whitespace error. |

CI của commit/PR mới, Compose structured-log gate và review độc lập vẫn chờ. CI success của PR #1–#7 chỉ xác nhận từng head cũ, không xác nhận working tree này.

## Kết quả sau khi mở PR

[PR #8](https://github.com/nguyendingluong20225878/JaLish/pull/8), head `939e7b9`: [GitHub Actions run 47291453778](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47291453778) `completed/success`, gồm Compose structured-log gate trên SHA này. Đây là CI của commit PR #8; review độc lập và kiểm tra log/alert production vẫn mở.
