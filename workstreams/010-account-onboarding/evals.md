# Evals — Account onboarding

## Kế hoạch trước code

- Component: chưa có profile thì không hiện form; profile mới có hai level `null`, timezone/goal mặc định; save gửi `version` và enum/null đúng; chỉ báo thành công sau ACK.
- 409 và lỗi mạng không báo đã lưu, không retry PUT với version cũ; Reload fetch server và reset draft có chủ ý.
- Auth refresh khi access hết hạn không làm mất draft; 401 cuối cùng dẫn về đăng nhập.
- Browser: account desktop/mobile 320/768/1280 px, focus/keyboard, zoom 200%, screenshot trạng thái mới/đã lưu/lỗi. Nếu browser không khả dụng, ghi rõ chưa kiểm.
- `npm test`, `npm run build`, secret scanner, `git diff --check`, CI trên SHA mới; không lấy CI PR #9 làm bằng chứng.

## Kết quả local 04/12/2026

| Lệnh/kiểm | Exit | Kết quả |
|---|---:|---|
| `npm test` tại `apps/web` | 0 | 4 test files, 13/13 test đạt. Lần đầu 1 test stale fail vì harness test không cập nhật prop sau reload; sửa harness phản ánh Workspace thực rồi chạy lại đạt. Test thêm: sign out lỗi vẫn ẩn profile/xóa password. Sau khi khóa fieldset lúc saving, assertion đầu kiểm nhầm property `disabled` của input thay vì fieldset; sửa assertion và chạy lại đạt. |
| `npm run build` tại `apps/web` | 0 | TypeScript + Vite build đạt. |
| `Invoke-WebRequest http://127.0.0.1:5173/account` | 0 sau sửa lệnh dev | HTTP 200. Lệnh Vite đầu truyền thừa `127.0.0.1` như root path gây 404; đã khởi động lại đúng bằng `npm run dev`. |
| In-app browser `/account` | đã xem | AX tree có label email/password và action; screenshot signed-out desktop đã xem. Form profile chỉ hiện sau login nên chưa có screenshot form. |
| `docker compose ps` | 1 | Docker Desktop daemon không chạy trong môi trường này; không mở được backend/Mailpit để đăng nhập và kiểm form thật. Không coi browser visual QA 320/768/1280, zoom 200%, keyboard/screen reader đã đạt. |

CI SHA mới, secret scanner, diff check và review độc lập chờ cập nhật. Không đánh dấu T003/T004 Done.

## CI của code sau PR

[PR #10](https://github.com/nguyendingluong20225878/JaLish/pull/10), head code `c2eb672`: [run 47295422038](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47295422038) `completed/success`, 4 job `credential-gate`, `frontend`, `backend`, `compose-smoke`. Run trước `f489e59` cũng success nhưng không dùng thay head mới. CI trên GitHub runner có Compose; local browser authenticated screenshot và review độc lập vẫn mở.
