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

## Kế hoạch bổ sung 04/12/2026 — browser fixture khi Docker không khả dụng

Thử `./infra/start-demo.ps1` trước. Nếu daemon vẫn không chạy, trang Vite dev-only dùng fake profile `.invalid`, không gọi API/backend; kiểm DOM, screenshot, keyboard/focus và state 200/409/mất ACK/reload/logout lỗi. Phân biệt bằng chứng UI fixture với E2E Auth thật và giữ nguyên review độc lập. Không đưa fixture vào production build.

## Bổ sung thực chạy trên working tree 04/12/2026

| Lệnh/kiểm | Exit | Bằng chứng và giới hạn |
|---|---:|---|
| `./infra/start-demo.ps1`; `docker info` | 1; 1 | Docker Desktop Linux Engine pipe không có. Không có Auth/PostgreSQL local E2E. |
| `npm test` tại `apps/web` | 0 | 4 files, 13/13 tests sau sửa UI signed-in. |
| `npm run build` tại `apps/web` | 0 | TypeScript và Vite thành công. `account-fixture.html` không nằm trong `dist`. |
| Browser thật trên Vite dev `account-fixture.html` | đã xem | Fixture `.invalid` chặn backend fetch; profile mới `version=0`, hai level `null`, direction EN→JA, timezone/goal mặc định. Profile đã lưu cho phép direction khác, level EN/JA độc lập, timezone, goal. Chỉ báo saved sau ACK giả lập; 409 khóa Save đến Reload; mạng mất ACK khóa Save, Reload lấy giá trị server; logout lỗi ẩn profile và xóa password. Đây là kiểm UI state, không xác nhận Auth API/DB. |
| Browser viewport 320/768/1280 CSS px | đã xem | `scrollWidth` tương ứng 305/753/1265, nhỏ hơn viewport. Ảnh ở `artifacts/pr10-ui/new-320.jpg`, `stale-320.jpg`, `saved-{320,768,1280}-after-fix.jpg`. Bản sửa quan sát được: khi đã login ẩn email/password/Register/Sign in, hiện session và Sign out. |
| Keyboard/AX | đã xem | Tab từ Save sang Reload và focus outline hiển thị; AX tree có label, radio/select, `status` và `alert`. Chưa kiểm screen reader thực. |
| Browser zoom/text scale 200% | chưa đạt | Browser không cung cấp điều khiển zoom tin cậy; thử phím zoom nhưng viewport/devicePixelRatio không đổi. Cần reviewer kiểm 200% trên browser hỗ trợ. |

Không coi fixture là end-to-end Auth. Reviewer Auth/UI độc lập còn mở; checklist ở `review-checklist.md`. CI phải kiểm lại trên SHA sau khi push, không lấy run của `2c9f33d` hay PR #9 thay thế.

## CI của bản sửa Account

PR #10 draft tại head code `7bf62e2925929bab9858d88b4bc5c331b8001b5f`: [run 47298255681](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47298255681) đã `completed/success` cho `frontend`, `backend`, `compose-smoke`, `credential-gate` (đọc GitHub Checks API ngày 04/12/2026). Đây là CI của commit có fixture và bản sửa UI; không thay thế Auth browser E2E hoặc review độc lập. Commit tài liệu ghi bằng chứng này đến sau code head, chỉ thay `evals.md`.
