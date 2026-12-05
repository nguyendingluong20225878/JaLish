# Evals — E3 Self-introduction

## Kế hoạch trước code

- Prototype: bấm qua unit/activity/submit/result/review; states loading/empty/offline/stale/unconfirmed; không fetch backend hoặc lộ đáp án trước submit. Screenshot 320/768/1280 và 200% text/zoom khi công cụ cho phép; Tab/Enter/Space, focus, label/status.
- API tương lai: PG thật kiểm migration/constraint, Auth owner A/B, profile direction, draft/retired, unit ↔ pair revision, GET không đáp án, attempt ID replay/mismatch, baseVersion race và rollback giữa attempt/progress; OpenAPI ↔ client DTO. Test outcome/exit/SHA ghi khi có code, không nhận CI cũ.
- Content: provenance, license, người duyệt khác người tạo và quyền xuất bản trước khi dùng trong học chính thức.

## Kết quả local 04/12/2026

| Lệnh/kiểm | Exit | Kết quả/giới hạn |
|---|---:|---|
| `npm test` tại `apps/web` | 0 | 4 test files, 13/13 tests; không phải test backend E3. |
| `npm run build` tại `apps/web` | 0 | TypeScript + Vite production build đạt; `e3-prototype.html` không được đưa vào `dist`. |
| `git diff --check` | 0 | Không có whitespace error. |
| Browser thật trên Vite dev `/e3-prototype.html` | đã xem | Đi Account → unit → activity → submit chưa xác nhận → retry ID → result → review; state loading/empty/offline/stale qua state lab. AX có heading, fieldset/legend, radio, alert/status. Chọn radio bằng Space, Tab tới Submit focus outline ~2.4px, Enter nộp. Trước submit DOM không có nhãn Answer/result; ví dụ Unit đã đổi tên khác câu hỏi. |
| Browser viewport 320/768/1280 CSS px | đã xem | Activity `scrollWidth` 305/753/1265 < viewport; ảnh `artifacts/e3-prototype/activity-{320,768,1280}.jpg`, `unconfirmed-320.jpg`, `result-768.jpg`. Ảnh trong `artifacts/` untracked, không đưa vào PR. |
| Zoom/text scale 200%, screen reader thực, usability 3–5 người | chưa kiểm | Browser automation không điều khiển zoom đáng tin; AX snapshot không thay thế screen reader. Cần người review thực hiện. |

Đây là prototype offline với ACK mô phỏng; không chứng minh API, Auth, PostgreSQL, quyền hay học liệu được duyệt. Không đánh dấu test của demo là bằng chứng learner/Auth thật. [PR #11 draft](https://github.com/nguyendingluong20225878/JaLish/pull/11) xếp trên PR #10. CI của head mới phải được kiểm sau commit tài liệu này; không lấy CI của base PR thay thế.
