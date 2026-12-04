# Evals — Profile contract

## Trước code

- PUT với `null` cho cả level: 200, DB lưu null và version tăng một lần.
- PUT với `"unknown"`, enum lạ, timezone offset/lạ: 400, version/row giữ nguyên.
- Stale version 409; JWT user khác không sửa profile của owner.
- SQL trực tiếp với level sai bị CHECK chặn; null hợp lệ. V6 áp dụng được trên DB có row legacy sai và migration restart không đổi dữ liệu.
- OpenAPI có enum/nullable ở request; TypeScript build/test. CI trên head mới, secret scanner và diff check.

## Kết quả trên working tree 04/12/2026

| Lệnh | Exit | Kết quả |
|---|---:|---|
| `mvn -B '-Dtest=DemoSlicePostgresTest,FoundationMigrationTest' test -q` | 0 sau sửa test | Ban đầu 1 assertion OpenAPI sai vì tài liệu là 3.1 (`type: [string,null]`), code validation/migration đạt; sửa assertion và full suite đạt. |
| `mvn -B test -q` | 0 | 5 reports, 25 tests, 0 failure/error trên PostgreSQL embedded 17.11. Kiểm null, invalid enum/timezone, version không đổi khi lỗi, stale version, DB CHECK và migration legacy/restart. |
| `npm test` và `npm run build` tại `apps/web` | 0, 0 | Client DTO union compile, frontend tests/build đạt. |
| `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs`, `git diff --check` | 0, 0, 0 | Scanner scoped tracked files và whitespace đạt. |

CI của PR profile và review độc lập còn chờ. V6 dùng `NOT VALID`: dữ liệu cũ sai vẫn còn, không tự sửa/xóa. Trước production đếm bằng query chỉ trả số lượng: `SELECT count(*) FROM user_profiles WHERE (english_level IS NOT NULL AND english_level NOT IN ('A2','B1','B2','C1')) OR (japanese_level IS NOT NULL AND japanese_level NOT IN ('N5','N4','N3','N2','N1'));`. Chỉ `VALIDATE CONSTRAINT` sau khi xử lý dữ liệu cũ có phê duyệt.

## CI sau khi mở PR

[PR #9](https://github.com/nguyendingluong20225878/JaLish/pull/9) head code `116c5b1`: [run 47292781436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47292781436) `completed/success`, 4 job `credential-gate`, `frontend`, `backend`, `compose-smoke`. Đây là bằng chứng CI cho code profile trên SHA đó; review độc lập và legacy audit vẫn mở.
