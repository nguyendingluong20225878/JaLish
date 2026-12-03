# Evals — Agent harness

Ngày 02/12/2026. Lệnh chạy tại gốc repo trên Node local, branch `codex/004-auth-005-content`, HEAD trước sửa `968126e`.

| Lệnh | Exit code | Kết quả |
|---|---:|---|
| `node --test evals/check-repo-secrets.test.mjs` | 0 | 5/5 fixture pass: example không báo sai, private env/key bị chặn, token/PEM giả được nhận diện, CLI thật trên Git repo tạm trả exit 1 và không in giá trị token. |
| `node evals/check-repo-secrets.mjs` | 0 | Không phát hiện trong các file Git đang theo dõi ở local. |
| `git diff --check` | 0 | Không có lỗi whitespace ở tracked diff trước khi stage; file mới được kiểm tiếp ở staged diff bên dưới. |

Sau khi tạo branch riêng `codex/006-agent-harness` và stage đúng 13 file của workstream này: `git diff --cached --check` exit 0; `node --test evals/check-repo-secrets.test.mjs` exit 0, 5/5; `node evals/check-repo-secrets.mjs` exit 0 khi cả script/test mới đã được Git theo dõi. `apps/web/dist/` và `artifacts/` vẫn chưa theo dõi, không được stage.

Giới hạn: gate không quét file chưa theo dõi, lịch sử Git, secret không khớp mẫu, remote secret store hay quyền của người chạy. Đây không phải full secret scan. CI trên commit chứa thay đổi này chưa chạy; kết quả CI của `22ac5ae` thuộc code trước đó. Không chạy lại Maven/PostgreSQL, frontend build hay Compose vì lát cắt này chỉ đổi gate/CI/tài liệu; các gate đó phải chạy trên PR mới trước review. UI screenshot/screen reader và review bảo mật độc lập của 004/005 vẫn mở.

Commit local `751c929` chứa đúng 13 file của workstream 006, dựa trên `968126e`. Sau commit, gate quét file tracked exit 0 và fixture 5/5 exit 0. `git push -u origin codex/006-agent-harness` đã được yêu cầu hai lần nhưng auto-review từ chối trước khi chạy: remote GitHub và payload chưa được người dùng xác nhận rõ cho hành động push. Không thử đường gián tiếp. Chưa có remote branch/PR/CI cho 006; cần phê duyệt rõ remote `https://github.com/nguyendingluong20225878/JaLish.git` và branch/payload trước khi push.

03/12/2026: Người dùng đã cho phép push đúng remote/branch ở trên. `git push -u origin codex/006-agent-harness` exit 0 tại `a273fe1`; remote branch đã có. Browser host trả `The browser access host is unavailable`, nên chưa thể tạo PR qua giao diện; GitHub connector được tìm thấy nhưng chưa cài/kết nối. Chưa có CI của 006 vì workflow chỉ chạy trên PR hoặc push `main`. Review độc lập và T004 vẫn mở.

04/12/2026: Tạo [PR nháp #3](https://github.com/nguyendingluong20225878/JaLish/pull/3) với head `codex/006-agent-harness`, base `codex/004-auth-005-content` bằng GitHub REST API. [Run 47160283417](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47160283417) trên head `2ef74aa`, attempt 1: `credential-gate`, backend, frontend và `compose-smoke` đều `completed/success`; workflow kết luận `success`. Đây là CI trên code 006 đã push, không thay thế review độc lập hoặc gate của 004/005. Commit tài liệu ghi bằng chứng này sẽ tạo run mới; cần xác nhận SHA cuối sau push.
