# Spec — Contract đề xuất cho bước Notice

Trạng thái: **đề xuất**, phụ thuộc [ADR 0011](../../docs/adr/0011-e3-notice-step.md) (Proposed). Chưa có code.

## Dữ liệu

Notice gắn với **unit revision** và có cùng vòng đời draft → in_review → approved → published. Sau khi publish, Notice bất biến theo trigger V7.

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `notice.lines[]` | 1–6 dòng, có thứ tự | Một dòng là một câu mẫu kèm nhãn vai, hoặc một ghi chú |
| `lines[].id` | uuid | Ổn định trong revision; dùng cho provenance `notice:<id>` |
| `lines[].japanese` | text, nullable | Câu mẫu tiếng Nhật (ví dụ `ケンです。`); null với dòng ghi chú |
| `lines[].roleEn` | text, bắt buộc | Nhãn vai hoặc ghi chú tiếng Anh; có thể trích tiếng Nhật (`さん`) |

Nội dung lượt đầu lấy nguyên từ packet §2 (bốn dòng):

| `japanese` | `roleEn` |
|---|---|
| ケンです。 | You say your own name. |
| ケンさんですか。 | You ask whether the other person is Ken. |
| こちらはケンさんです。 | You introduce Ken to someone else. |
| — | You don't add さん to your own name. |

## Provenance và duyệt

- Thêm component key `notice:<lineId>` vào `learning_component_provenance`, cùng các trường hiện có (author, sourceKind `original`, referenceNote, rightsBasis, licenseCode, attribution).
- CMS create/review trả và nhận Notice. Approve vẫn yêu cầu `rightsConfirmed=true` cho toàn revision.
- Lượt này **không xác nhận quyền** cho câu Notice. Bước đó là việc của Content owner khi đưa Notice vào packet hoặc CMS.

## Learner GET `/api/v1/learning/units/self-introduction`

- Thêm `notice: { lines: [{ id, japanese|null, roleEn }] } | null`. Unit revision không có Notice thì trả `null`, nên client cũ vẫn chạy.
- `attributions` có thêm credit của các dòng Notice.
- Ai thấy gì, trước và sau khi trả lời:
  - **Trước khi trả lời:** learner thấy Notice và prompt cùng các option. Explanation vẫn ẩn như hiện nay.
  - **Sau khi trả lời:** learner thấy result và explanation (POST attempt không đổi). Notice vẫn mở lại được.

## Progress

- **Không lưu.** Đọc Notice không có endpoint ghi và không đổi `progress.version` hay `state`.
- Client có thể nhớ "đã mở Notice" trong `sessionStorage` chỉ để UI thu gọn. Dữ liệu này không phải bằng chứng học, không gửi lên server và bị xóa khi sign-out (như pending attempt).
- Nếu sau này cần biết learner đã đọc, việc đó cần ADR riêng về dữ liệu học và retention (liên quan ADR 0007).

## Lỗi

Không có mã lỗi mới. Notice đi cùng response GET hiện có (`401`/`403 PROFILE_INCOMPLETE`/`DIRECTION_UNAVAILABLE`/`404`/`410`/`503`).

## UI (brief)

- **Thứ tự đọc:** tiêu đề unit → mục tiêu → Notice (khối "Notice", danh sách có thứ tự) → câu hỏi. Notice mở sẵn ở lần đầu; sau khi trả lời thì thu gọn thành `<details>` để mở lại.
- **Mỗi dòng:** câu tiếng Nhật trong `<span lang="ja">`, rồi nhãn vai. Ghi chú dùng `MixedLanguageText` để `さん` có `lang="ja"`.
- **Trạng thái:**
  - loading/lỗi dùng chung với unit GET;
  - `notice=null` thì không hiện khối Notice;
  - unit retired (410) thì không hiện Notice cũ.
- **Kiểm:** 320/768/1280 px, 200% text, keyboard và screen reader thật (đọc đúng tiếng Nhật).
