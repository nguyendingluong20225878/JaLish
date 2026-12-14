# Màn CMS cho unit revision — brief và state inventory

Ngày 14/12/2026 · nhánh `codex/021-auto-night` · ticket 04 của phiên tự chạy. Theo [hướng dẫn UI/UX](../../docs/uiux/ai-uiux-guide.md) §11.2. Màn này không đổi API hay schema.

## Brief

- **Màn hình/flow:** phần "Learning unit revision" trong `/cms`, đặt dưới phần review pair.
- **Người dùng và việc cần làm:**
  - Editor mở revision theo ID và nộp duyệt.
  - Publisher (khác tác giả) đọc mọi thành phần mà learner sẽ thấy, cùng provenance từng thành phần, rồi Approve và Publish.
- **Một hành động chính theo trạng thái:**
  - `draft`: Submit for review.
  - `in_review`: Approve, chỉ bật khi đã tick "I checked source rights and attribution".
  - `approved`: Publish.
  - `published`: không có hành động.
- **Tông giọng:** vận hành, tiếng Anh ngắn; không hiển thị code lỗi thô.
- **Nội dung EN/JA:** title, objective, prompt, explanation (tiếng Anh có thể trích tiếng Nhật) và 2–4 option tiếng Nhật. Mọi đoạn tiếng Nhật đi qua `MixedLanguageText`, nên được bọc trong span `lang="ja"`. Màn không có tiếng Việt.
- **Ràng buộc API:** dùng `learningContentApi` hiện có (`GET /cms/units/revisions/{id}` và `submit`/`approve`/`publish` kèm `version`). Server là nơi chặn role, tác giả tự duyệt (`SELF_APPROVAL_FORBIDDEN`), cờ publish và `baseVersion`.
- **Component/token:** `workspace-card`, `workspace-form`, `workspace-actions`, `workspace-check` và token `--danger`/`--danger-soft`/`--line`. Bổ sung `workspace-unit` (dl), `workspace-table` (bảng provenance cuộn ngang trên màn hẹp) và `workspace-error`.
- **Accessibility:**
  - Trạng thái bận và thành công qua `role="status"` (`aria-live="polite"`); lỗi qua `role="alert"`.
  - Bảng provenance có `th scope`.
  - Checkbox có label.
  - Nút bị vô hiệu khi đang gửi.
  - Option đúng được ghi bằng chữ "(correct answer)", không chỉ bằng màu.
- **Thiết bị cần kiểm:** 320/768/1280 px và 200% text. **Chưa kiểm**, xem Giới hạn.

## State inventory

| Trạng thái | Hiển thị | Hành động |
|---|---|---|
| Empty (chưa tải) | "No unit revision loaded yet." | Nhập ID; nút Load bị khóa khi ID trống |
| Loading | status "Loading revision…" | Mọi nút khóa |
| draft | Nội dung, option đúng, provenance, Status Draft | Submit for review |
| in_review | Như trên | Checkbox quyền + Approve (khóa tới khi tick) |
| approved | Như trên | Publish |
| published | "Learners can see this revision." | Không có |
| 400 `RIGHTS_NOT_CONFIRMED` / khác | Thông báo hành động cần làm | Reload revision |
| 401 | "Sign in again to continue." | — |
| 403 `SELF_APPROVAL_FORBIDDEN` / `FORBIDDEN` / `PUBLICATION_NOT_CONFIGURED` | Copy riêng cho từng code | Reload revision |
| 404 `UNIT_REVISION_NOT_FOUND` | "No unit revision has this ID…"; không hiện nội dung cũ | Sửa ID |
| 409 `STALE_*` / `PAIR_REVISION_NOT_PUBLISHED` | Yêu cầu reload / publish pair trước | Reload revision |
| 503 / mất mạng | "…Reload the revision to see whether your action was saved." | Reload revision |

## Quyết định

- **Không có form tạo unit mới** trong lượt này. Lý do: unit được tạo từ packet bằng `trial/import-packet-trial.ps1`, và một form nhiều thành phần kèm provenance là phạm vi riêng. Cách đảo ngược: thêm form gọi `learningContentApi.create`.
- **Nút Approve vẫn hiện với người tạo revision.** Review DTO không trả người tạo, nên client không biết ai là tác giả. Muốn ẩn nút thì phải thêm trường vào API, mà ticket cấm đổi API. Hiện tại, server trả 403 `SELF_APPROVAL_FORBIDDEN` và UI nói rõ "A different Publisher must approve it". Hướng tiếp theo: thêm `createdByMe` vào review response, kèm ADR, OpenAPI, DTO và test trong cùng PR.
- **Sau mỗi hành động thì tải lại revision** thay vì tự cập nhật state, để hiển thị đúng `version` và trạng thái đã commit.

## Kiểm chứng

- [UnitRevisionReview.test.tsx](../../apps/web/src/features/content/UnitRevisionReview.test.tsx): 15 test với API mock cho mọi dòng trong inventory, `lang="ja"`, số dòng provenance và việc không lộ code lỗi thô.
- `npm test`: 53/53.
- `npx tsc -b`: exit 0.
- `npm run build`: exit 0.

## Giới hạn

- Chưa chụp screenshot UI chạy thật ở 320/768/1280 px hoặc 200% text, và chưa kiểm keyboard/screen reader thật: môi trường phiên tự chạy không có trình duyệt điều khiển được. Theo hướng dẫn UI §8, visual QA của màn này **chưa hoàn thành**.
- Test chỉ dùng API mock; chưa chạy với Spring/PostgreSQL thật. Hành vi server đã có trong `LearningContentPostgresTest` và `SelfIntroductionPacketPostgresTest`.
