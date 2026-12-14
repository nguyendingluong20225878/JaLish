# ADR 0010 — Lemma mẫu `[name]` và dùng lại sense trùng nghĩa

- Ngày đề xuất: 14/12/2026
- Trạng thái: **Proposed**. Agent soạn trong phiên tự chạy, ticket 05; chưa có code phụ thuộc. Chủ dự án `nguyendingluong20225878` chấp thuận hoặc từ chối.
- Liên quan: [ADR 0005](0005-content-revision-boundary.md), [packet N5](../../workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md) §3 (mô hình và giới hạn của `[name]`), [đặc tả hệ thống](../spec/system-spec.md) (concept/lexeme/sense).

## Bối cảnh

Packet N5 đầu tiên dùng lemma `I'm [name]` ↔ `[name]です`. Ở đây `[name]` chỉ là **nhãn biên tập nội bộ**. Display và reading trả cho learner luôn là câu cụ thể, không chứa `[name]`.

Trong [`JdbcContentService.create`](../../backend/src/main/java/app/jalish/infrastructure/JdbcContentService.java):
- `lexeme(language, lemma, pos)` **dùng lại** lexeme nhờ `ON CONFLICT (language_code, normalized_lemma, part_of_speech) DO NOTHING`;
- nhưng mỗi lần tạo pair luôn `INSERT INTO senses` hai sense **mới**, một EN và một JA, với `definition_en` lấy từ request.

Hệ quả: pair thứ hai cùng mẫu (ví dụ cùng cách nói tên mình, ngữ cảnh khác) sinh thêm sense trùng nghĩa trên cùng lexeme. Theo [đặc tả](../spec/system-spec.md), một lexeme có nhiều sense và mỗi sense là **một nghĩa cụ thể**. Sense trùng làm hỏng ý nghĩa đó: thống kê theo sense, gom concept và việc chọn đúng nghĩa khi biên tập đều bị nhân đôi.

Ba lần AI review packet N5 đều nêu điểm này cần quyết trước pair thứ hai. Hiện DB chỉ có một pair theo mẫu này, nên chưa có dữ liệu trùng.

Ràng buộc từ ADR 0005 và đặc tả: pair revision snapshot display, reading và định nghĩa. Không sửa sense/lexeme đã được revision published tham chiếu nếu thay đổi ảnh hưởng ngữ nghĩa hiển thị.

## Lựa chọn

| # | Lựa chọn | Migration | API/OpenAPI | UI CMS | Ưu | Nhược |
|---|---|---|---|---|---|---|
| A | **Giữ nguyên**: mỗi pair một cặp sense mới | Không | Không | Không | Không tốn gì; snapshot vẫn đúng cho learner | Sense trùng tăng theo số pair; thống kê/concept theo sense sai dần; dọn về sau phải gộp sense mà không đổi pair đã publish |
| B | **Chọn lại sense có sẵn bằng ID**: `CreatePair` nhận thêm `enSenseId`/`jaSenseId` tùy chọn; thiếu thì tạo sense mới như nay | Không bắt buộc (index `senses(lexeme_id)` đã có) | Thêm 2 trường tùy chọn; thêm `GET /cms/lexemes/{id}/senses` (editor) để chọn | Ô chọn "Use an existing sense" sau khi nhập lemma | Additive, đảo ngược được; Editor quyết định nghĩa có trùng hay không (đúng tinh thần "không suy diễn"); không đụng dữ liệu đã publish | Cần UI chọn sense; Editor có thể vẫn tạo trùng nếu không chọn |
| C | **Tự gộp theo khóa văn bản**: dùng lại sense khi cùng lexeme và cùng `definition_en` đã chuẩn hóa | Có thể thêm unique index `(lexeme_id, lower(definition_en))`, nhưng sẽ hỏng nếu dữ liệu cũ đã trùng | Không đổi, nhưng ngữ nghĩa create đổi ngầm | Không | Không cần UI | Hai nghĩa khác nhau dễ bị gộp vì định nghĩa giống chữ; sửa một dấu câu là tạo sense mới; trái quy tắc "không suy diễn"; khó đảo ngược khi đã gộp |
| D | **Mô hình template/slot riêng**: bảng `pattern_templates` (mẫu `I'm {name}` ↔ `{name}です`) và `template_slots`; pair trỏ tới template, server render câu cụ thể | Thêm 2–3 bảng và FK tùy chọn từ `pair_revisions` | Contract mới cho template, slot và render; learner GET phải giữ snapshot đã render | Màn biên tập template | Biểu diễn đúng "mẫu câu"; mở đường cho ôn mẫu tổng quát và tên động | Phạm vi lớn; chưa có yêu cầu sản phẩm cho tên động; dễ làm lộ `[name]` cho learner nếu render lỗi; cần ADR về render và snapshot |

## Khuyến nghị

Chọn **B**. Giữ `[name]` là nhãn biên tập (như packet §3); hoãn D tới khi có yêu cầu sản phẩm cho tên động hoặc ôn mẫu tổng quát.

Lý do:
1. **Đúng đặc tả:** người biên tập, không phải heuristic, quyết định hai pair có cùng nghĩa hay không. C trái quy tắc này.
2. **An toàn dữ liệu:** chỉ thêm trường tùy chọn và một endpoint đọc. Không sửa sense hay pair đã publish. Snapshot trong `pair_revisions` không đổi.
3. **Đảo ngược được:** bỏ hai trường và endpoint là trở lại hành vi A. Không có migration phá hủy.
4. **Phạm vi nhỏ nhất đủ dùng:** chặn trùng từ pair thứ hai trở đi, không cần mô hình template.

## Contract đề xuất cho B (chưa code)

- `POST /api/v1/cms/pairs`: thêm `enSenseId: uuid | null` và `jaSenseId: uuid | null`.
  - Khi có ID, server kiểm sense tồn tại và thuộc lexeme khớp `(language, normalized lemma, part of speech)` của request. Sai thì trả `400 SENSE_MISMATCH`.
  - Khi có ID, server bỏ qua `englishDefinition` hoặc `japaneseSenseDefinition` tương ứng cho sense, nhưng vẫn snapshot `definition_en` của revision từ request như hiện nay.
- `GET /api/v1/cms/lexemes/senses?language=&lemma=&partOfSpeech=` (role editor): trả danh sách `{senseId, definitionEn, usageNoteEn, pairCount}` để Editor chọn. Không public.
- OpenAPI, client DTO (`CreatePair`), PostgreSQL test và đặc tả cùng một PR theo AGENTS.md. Test gồm: dùng lại sense đúng lexeme, `SENSE_MISMATCH` khác lexeme hoặc khác ngôn ngữ, không truyền ID thì hành vi như cũ, rollback khi lỗi giữa chừng.
- UI CMS: sau khi nhập lemma và từ loại, hiện danh sách sense có sẵn kèm lựa chọn "Create a new sense" (mặc định).

## Migration và rollback

- **B:** không cần migration. Có thể thêm index nếu đo thấy chậm, cũng là thay đổi additive. Rollback bằng cách gỡ hai trường và endpoint; sense đã dùng lại vẫn hợp lệ vì FK không đổi.
- **Dữ liệu cũ:** hiện chỉ có một pair theo mẫu `[name]`, nên không cần gộp sense. Nếu sau này có sense trùng, việc gộp là thao tác dữ liệu riêng và cần người phụ trách phê duyệt theo AGENTS.md. ADR này không quyết định việc gộp.

## Chưa quyết / cần chủ dự án

- Chấp thuận B, hoặc chọn A/C/D.
- Có cần chặn tạo pair thứ hai theo mẫu `[name]` cho tới khi B được code không? Đề xuất: có. Chặn bằng quy trình biên tập, không bằng code.
