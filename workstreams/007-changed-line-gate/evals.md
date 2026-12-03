# Evals — Changed-line gate

Ngày 03/12/2026. Branch local `codex/007-whitespace-gate` từ `2ef74aa` của workstream 006.

| Lệnh / phép thử | Exit code | Kết quả |
|---|---:|---|
| `git diff --check` trên working tree sau sửa workflow | 0 | Không có lỗi whitespace trong tracked diff hiện tại. Đây chỉ là kiểm local; CI mới dùng range rõ ràng. |
| Git repo tạm: `git diff --check HEAD^..HEAD` sau commit có trailing whitespace | 2 | Git báo `trailing whitespace`; negative case phát hiện lỗi. |
| Git repo tạm: cùng lệnh sau commit sửa dòng | 0 | Positive case pass. Repo tạm nằm trong OS temp và đã dọn sau test. |
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5 fixture pass; regression cho gate 006. |
| `node evals/check-repo-secrets.mjs` | 0 | Scan file tracked hiện tại pass. |

Sau khi stage đúng 9 file của 007: `git diff --cached --check` exit 0; credential scan exit 0 và 5/5 fixture pass khi tài liệu 007 đã nằm trong Git index. Hai thư mục `apps/web/dist/`, `artifacts/` vẫn untracked, không stage.

Giới hạn: chưa có PR/remote CI cho branch 007; GitHub browser host đang không khả dụng và GitHub connector chưa kết nối. Cần kiểm workflow thực tế trên PR và push `main` trước khi gọi gate hoàn tất. Không chạy lại Maven/PostgreSQL/frontend/Compose vì không đổi app; CI trên commit mới vẫn phải chạy chúng. Các gate review độc lập của 006 và 004/005 còn mở.

Commit `18f4bdd` đã push lên `origin/codex/007-whitespace-gate` (exit 0), nhưng workflow chỉ trigger trên PR hoặc push `main`, nên chưa có CI của 007. Rà soát sau push: giữ tên job `credential-gate` thay vì đổi sang `source-gate` để không làm đổi status check khi branch protection chưa được xác nhận; commit sửa `361b502` đã push thành công (exit 0). Chưa kiểm được branch protection bên ngoài repo.

04/12/2026: Tạo [PR nháp #4](https://github.com/nguyendingluong20225878/JaLish/pull/4) với head `codex/007-whitespace-gate`, base `codex/006-agent-harness` bằng GitHub REST API. [Run 47160362272](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47160362272) trên head `ea35553`, attempt 1: `credential-gate` (gồm changed-line check), backend, frontend và `compose-smoke` đều `completed/success`; workflow kết luận `success`. Sau đó base 006 nhận commit tài liệu `2fb4228`; cần kiểm CI/merge của PR #4 trên base cập nhật và SHA cuối sau commit tài liệu này. Review độc lập vẫn mở.
