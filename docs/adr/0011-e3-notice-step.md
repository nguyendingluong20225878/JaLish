# ADR 0011 — Bước Notice trước practice E3

- Ngày đề xuất: 14/12/2026
- Trạng thái: **Proposed**. Agent soạn trong phiên tự chạy, ticket 06; chưa có code. Chủ dự án `nguyendingluong20225878` chọn phương án và chấp thuận hoặc từ chối.
- Liên quan: [ADR 0006](0006-e3-learning-boundary.md) (2A/3A, giữ nguyên), [ADR 0007](0007-learning-history-retention.md), [ADR 0008](0008-ai-content-review-internal-stage.md), [packet N5 §2](../../workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md#2-điều-kiện-học-trước-và-bước-notice), [workstream 013](../../workstreams/013-e3-notice-step/spec.md).

## Bối cảnh

MCQ Self-introduction dùng `さん`, `か` và `こちら` trong distractor. Nếu chưa được dạy các dấu hiệu này, learner phải đoán. Chủ dự án đã chọn thêm một bước đọc ngắn "Notice" (ba câu với Ken và một ghi chú) đặt trước practice. Cho tới khi có bước này, MCQ không được dùng như bài học độc lập cho learner thật.

Schema hiện tại không biểu diễn được Notice:
- V7 giới hạn `activity_type = 'single_choice'` và mỗi unit revision chỉ có một activity (`unit_revision_id UNIQUE`).
- Unit revision chỉ có title, objective, prompt và explanation.

## Lựa chọn

| # | Lựa chọn | Migration | API | Progress/attempt | Đánh giá |
|---|---|---|---|---|---|
| A | **Nội dung Notice thuộc unit revision**: bảng `learning_unit_notice_lines` (unit_revision_id, id, display_order, japanese nullable, role_en), provenance `notice:<id>` | Thêm 1 bảng, FK, unique `(unit_revision_id, display_order)`, trigger bất biến như V7 | Learner GET thêm `notice` (nullable); CMS create/review thêm `notice` | Không đổi; đọc không ghi gì | Nhỏ nhất, additive; giữ nguyên contract attempt và logical activity ID; `null` tương thích client cũ |
| B | **Activity type mới `notice`**: nới CHECK, bỏ unique một-activity-mỗi-unit, thêm thứ tự activity | Đổi constraint V7 (nới), thêm cột thứ tự | Learner GET trả danh sách activity; attempt phải phân biệt loại | Phải quyết Notice có ACK hay progress không; ảnh hưởng 2A và `baseVersion` | Linh hoạt cho nhiều bước, nhưng đổi ngữ nghĩa unit/attempt đã chốt ở ADR 0006 và phạm vi lớn |
| C | **Unit học trước riêng** (reading-only) và quan hệ prerequisite giữa các unit | Thêm loại unit và bảng prerequisite | Catalog nhiều unit, trạng thái khóa/mở | Cần progress cho unit đọc | Đúng hướng lâu dài khi có nhiều unit, nhưng hiện chỉ có một unit và chưa có catalog; quá sớm |
| D | **Nhúng Notice vào `objectiveEn`/`explanationEn`** | Không | Không | Không | Không cần code, nhưng explanation bị ẩn trước khi trả lời và objective không có cấu trúc; không gắn được `lang="ja"` theo dòng hay provenance riêng. Loại |

## Khuyến nghị

Chọn **A**.

1. **Đúng ADR 0006:** contract attempt, `baseVersion` và progress 2A/3A không đổi. Đọc Notice không phải practice attempt.
2. **An toàn và đảo ngược được:** chỉ thêm bảng và trường nullable. Bỏ tính năng thì learner GET trả `notice=null`; không đổi hay xóa cột có dữ liệu.
3. **Đủ dùng:** biểu diễn đúng 4 dòng ở packet §2. Provenance theo từng dòng nên duyệt và xác nhận quyền như các thành phần khác.
4. **Không chặn đường sau:** khi cần nhiều bước hoặc nhiều unit, B hoặc C có thể chuyển dữ liệu A sang. Lúc đó cần ADR riêng.

Progress: **không lưu** việc đọc Notice phía server. Lý do: chưa có nhu cầu sản phẩm, và mọi dữ liệu học mới phải qua retention (ADR 0007, đang Proposed).

## Tác động nếu chấp thuận A

- **Migration (V10, additive):**
  - bảng `learning_unit_notice_lines`;
  - CHECK `role_en` không rỗng; `japanese` null hoặc không rỗng;
  - tối đa 6 dòng (kiểm ở service);
  - trigger chặn sửa hoặc xóa khi revision đã `published`, như V7/V8;
  - mở rộng kiểm provenance để yêu cầu đủ `notice:<id>` trước approve.
- **API/OpenAPI:**
  - `GET /api/v1/learning/units/self-introduction` thêm `notice`;
  - `POST /cms/units` và `GET /cms/units/revisions/{id}` thêm `notice`;
  - không có mã lỗi mới ngoài `400 INVALID_LEARNING_CONTENT` cho dòng sai.
- **Client DTO:** `apps/web/src/features/learning/api.ts` và `features/content/learning.ts`.
- **UI:** khối Notice trong `/learn` và CMS unit review, theo brief ở [spec 013](../../workstreams/013-e3-notice-step/spec.md#ui-brief).
- **Test PostgreSQL:**
  - GET không lộ draft;
  - Notice không chứa đáp án;
  - GET không ghi progress;
  - provenance thiếu dòng thì không approve được;
  - trigger bất biến;
  - rollback.
- **Nội dung:** Content owner đưa câu Notice vào packet và xác nhận quyền, rồi chạy AI review theo ADR 0008 trước khi nhập DB thử. ADR này không xác nhận quyền.

## Rollback

- Trước khi có dữ liệu: revert PR.
- Sau khi có dữ liệu: ngừng trả `notice` (trả `null`) và giữ bảng. Không xóa dữ liệu đã publish nếu chưa có người phụ trách phê duyệt.

## Chưa quyết / cần chủ dự án

- Chọn A, B, C hoặc D.
- Notice mở sẵn lần đầu và thu gọn sau khi trả lời (đề xuất), hay luôn mở?
- Giới hạn 6 dòng có phù hợp không?
