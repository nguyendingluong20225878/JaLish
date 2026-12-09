# AI review lần 2 — packet N5 blob `b7c26cc` — 07/12/2026

Theo [ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md). Đây là **AI review**, không phải duyệt Publisher. Lần 1: [ai-review-2026-12-07-e87ff0a.md](ai-review-2026-12-07-e87ff0a.md).

## Điều kiện chạy và giới hạn độc lập

- Agent riêng, không nhận lịch sử soạn nháp hay kết quả review lần 1. Đầu vào: bản sao packet đúng blob `b7c26cc8c0c81be8538dfa0888aaa40d323ed3e3` (commit `78c742618fcdeb07ef0d550b051d8c240056c8c6`) và prompt nguyên văn từ [ai-review-prompt.md](ai-review-prompt.md).
- Đã yêu cầu Sonnet 5.5; agent tự báo **Sonnet 5.5 (claude-sonnet-5-5)**, khác model soạn nháp (Opus 5.5) nhưng cùng nhà cung cấp Anthropic.
- Agent không mở nguồn Irodori/Marugoto, không tự kiểm blob và không xem code CMS.

## Kết quả nguyên văn

```text
**Model và phiên bản:** Sonnet 5.5 (claude-sonnet-5-5), theo thông tin hệ thống cung cấp cho tôi.

**SHA/blob đã đọc:** Tôi chỉ đọc file packet.md, theo lời bạn là blob `b7c26cc8c0c81be8538dfa0888aaa40d323ed3e3`. Tôi không tự tính hay kiểm blob, SHA và commit. Tôi không mở nguồn tham khảo https nào (Irodori, Marugoto) và không đọc file nào khác.

A1 — Đạt — Chỉ B "ミナです。" đúng với prompt "You are Mina… give your own name politely?". A "ミナさんですか。" là câu hỏi, C "こちらはミナさんです。" là giới thiệu người khác, nên không option nào khác đúng. Đúng một đáp án.

A2 — Đạt — A tự nhiên khi hỏi xác nhận người đối diện. Lỗi của A là nhầm hành động (hỏi thay vì nêu tên). C tự nhiên khi giới thiệu bạn tên Mina cho người khác. Lỗi của C là nhầm đối tượng (giới thiệu người khác thay vì chính mình). Cả hai đều đúng ngữ pháp.

A3 — Cần người quyết — B có ba dấu hiệu lộ đáp án mà không cần hiểu hành động giao tiếp:
- B ngắn nhất.
- B là option duy nhất không có "さん".
- Chuỗi "ミナです。" trùng display của pair, mà endpoint public có thể cho learner thấy.

Packet đã nêu cả ba và chủ dự án chấp nhận. Có thêm hai điểm packet chưa nêu rõ:
- Từ "politely" trong prompt có thể khiến người mới nghĩ "さん" là dấu hiệu lịch sự và chọn A hoặc C. Từ này còn trùng với objective.
- Cả hai distractor đều chứa "さん", nên chỉ cần một quy tắc là loại được cả hai.

Đề xuất: thêm distractor "ミナですか。" ở revision sau, như packet đã gợi ý. Publisher phải ghi rõ có chấp nhận giới hạn này không.

A4 — Đạt — Feedback là: “ミナです。” gives your own name politely. “ミナさんですか。” asks whether the other person is Mina. “こちらはミナさんです。” introduces Mina to someone else. Nghĩa đúng, đủ ngắn, đủ ba option. Feedback không nói vì sao "さん" không gắn vào tên mình, nên hơi thiếu về mặt dạy. Chủ dự án đã quyết giữ nguyên, nên không bắt buộc sửa. Đề xuất nhẹ: "introduces another person named Mina to someone else".

A5 — Đạt — "I'm Mina." ↔ "ミナです。" cùng nghĩa trong ngữ cảnh tự giới thiệu. Reading "ミナです" khớp display bỏ dấu câu. Nhận xét nhỏ: reading viết bằng katakana trùng display nên không thêm thông tin, và tôi không rõ quy ước của hệ thống về trường này.

A6 — Đạt — Definition EN, definition sense JA, usage note, context EN/JA và example "I'm Ken." ↔ "ケンです。" đều xoay quanh một sense: nói tên của chính mình khi gặp lần đầu. Nhận xét nhỏ: "Said to tell someone…" hơi gượng, có thể đổi thành "Used to tell someone…".

A7 — Không đạt — Chuỗi vượt mức N5 là `contextJapanese` "はじめて会った人に、名前を言うとき。":
- "会った" là dạng quá khứ thể thông thường (た-form). Dạng này thường được dạy ở mức N4, sau khi học thể ます.
- "言うとき" (động từ thể từ điển + とき) thường là N4. Tôi dựa vào thứ tự giáo trình phổ biến, vì JLPT không công bố danh sách chính thức.

Các kanji 会, 人, 名, 前, 言, 私 đều thuộc N5, và "こちら", "さん", "か", "です" thuộc N5. Packet tự nhận bản này "ở mức N5", nhận định đó chưa đúng.

Đề xuất đổi sang cấu trúc đơn giản hơn, ví dụ "はじめて人に会います。名前を言います。" hoặc "はじめまして。名前を言います。". Cách thứ hai trùng cụm trong nguồn, nên Publisher cần xem lại.

English learner copy dùng "scenario", "objective" ở mức B1 hoặc cao hơn. Mức N5 không áp cho tiếng Anh, nên tôi không kết luận lỗi.

A8 — Đạt — Tôi không thấy tiếng Việt trong learner copy hay trường pair. "I'm" dùng nháy ASCII nhất quán. Dấu "。" và khoảng trắng đúng. Feedback dùng nháy kép cong “ ”, lemma dùng nháy ASCII, nên cần nhập đúng ký tự khi đưa vào CMS. Tôi không kiểm được chuỗi thực tế trong CMS.

B1 — Cần người quyết — Các lập luận ở §1–§2 đều tôi tự kiểm được: A và C khác lỗi, A và C đều tự nhiên trong tình huống riêng, và việc lược "私は" là đúng. Giới hạn packet chưa nêu rõ, ngoài điểm "politely" ở A3:
- Điểm cần quyết: prompt cố định tên "Mina" trong cả vai lẫn option, nên câu hỏi chủ yếu đo việc nhận ra khung câu, không đo việc tự nêu tên khác.
- Các khẳng định về Irodori và Marugoto (mức 入門, A2, số bài, can-do) tôi không kiểm được.

B2 — Cần người quyết — Điều kiện học trước (`[name]です`, `さん`, `か`, `こちら`) hợp lý. Câu mẫu Notice "ケンです。", "ケンさんですか。", "こちらはケンさんです。" tự nhiên. Nhãn "You check if the other person is Ken." đúng ý, có thể đổi "check" thành "ask whether". Hai điểm cần xem:
- Bảng Notice không nêu quy tắc "không gắn さん sau tên mình", dù điều kiện (2) yêu cầu. Nên thêm một dòng.
- Packet tự nhận chưa rà "こちら" trong Irodori L3, nên điều kiện (4) chưa có nguồn đối chiếu.

Packet đã nêu rõ mức chuyển giao thấp (chỉ đổi Ken thành Mina).

B3 — Cần người quyết — "I'm [name]" ↔ "[name]です", loại expression, chấp nhận được làm nhãn nội bộ vì không lộ cho learner. Có ba rủi ro:
- Placeholder "[name]" trong trường lemma, trong khi CMS không hiểu template.
- Mỗi pair tạo sense mới trên cùng lexeme, nên sinh ra nhiều sense trùng nghĩa. Packet đã nêu điểm này và để lại làm quyết định trước pair thứ hai.
- Việc dùng dạng co "I'm" làm lemma khác thông lệ lemma từ điển, nhưng nhất quán với display.

Cần chủ dự án quyết trước khi tạo pair thứ hai.

B4 — Cần người quyết — Tám thành phần đều có đủ các trường: referenceNote, authorName, attribution, licenseCode, sourceKind, rightsBasis. Pair không có attribution và referenceNote vì CMS không có cột, và packet nói rõ điều đó. Vai trò AI và vai trò nguồn tham khảo được mô tả nhất quán ("Drafted with AI assistance… used only to check usage. No text or assets imported."). Có ba điểm cần lưu ý:
- referenceNote của pair chỉ nằm trong packet/PR, không nằm trong CMS, nên Publisher không thấy nó trong màn review CMS.
- `contextJapanese` giống cụm câu mở bài L3-1 nhưng referenceNote của pair chỉ liệt kê "L3-1" chung chung.
- Xác nhận quyền là lời tự khai của Content owner qua phiên agent, do agent ghi lại, và tôi không thể xác minh.

B5 — Cần người quyết — Các khung câu ngữ pháp quy định ("[name]です", "…さんですか", "こちらは…さんです") không có dấu hiệu chép. Điểm đáng lo là `contextJapanese` "はじめて会った人に、名前を言うとき。". Packet tự nhận nó trùng cụm mở bài L3-1. Tôi không mở nguồn nên không xác nhận được mức độ trùng. Tôi cũng không kiểm được các câu khác trong bảng với nguồn.

B6 — Đạt — "N5 đề xuất" luôn kèm giải thích ("ước lượng nội bộ… không chứng nhận trình độ"). Packet cũng nói MCQ không phải unit hay khóa hoàn chỉnh và không nên dùng làm bài học độc lập. Hai chỗ nên sửa để nhất quán: tiêu đề "Self-introduction N5" đứng một mình không có "đề xuất", và các từ "unit" ở nhiều nơi có thể bị hiểu quá. Learner copy không chứa nhãn N5.

**Tóm tắt:**
- **Pair:** Cần sửa. Trường `contextJapanese` vượt mức N5. Các trường khác nhất quán.
- **Unit/MCQ:** Cần sửa nhẹ. Đáp án đúng và duy nhất, hai distractor hợp lệ. Giới hạn gợi ý đáp án đã được ghi nhận và chủ dự án chấp nhận, nên không bắt buộc sửa.
- **Các thay đổi bắt buộc trước khi dùng:**
  1. Viết lại `contextJapanese` bằng cấu trúc N5, ví dụ "はじめて人に会います。名前を言います。". Sau đó cần Content owner xác nhận quyền lại cho trường mới.
  2. Publisher ghi rõ có chấp nhận ba gợi ý lộ đáp án ở B hay không.
  3. Nên thêm quy tắc "không gắn さん sau tên mình" vào Notice. Điều này là khuyến nghị, không bắt buộc cho lần dùng nội bộ.
- **Giới hạn của bản review này:**
  - Tôi không mở Irodori hay Marugoto, nên không kiểm được các trích dẫn bài, số câu, nhãn mức và mức độ trùng với nguồn.
  - Tôi không kiểm được blob, SHA, trạng thái CMS, hành vi API (V3/V4/V7) hay xác nhận quyền.
  - Phân loại N5 của tôi dựa trên kiến thức chung về giáo trình và JLPT, không có danh sách chính thức.
  - Tôi không đánh giá âm thanh hay UI.
```

## Xử lý (07/12/2026)

| Mục | Xử lý |
|---|---|
| A7 — `contextJapanese` dùng thể た và thể từ điển + とき | Content owner chọn `はじめての人に、名前を言います。`: chỉ thể ます, bỏ khung câu của Irodori L3-1. Không chọn câu reviewer gợi ý `はじめて人に会います。…` vì dễ hiểu thành “lần đầu tiên trong đời gặp người”. Chờ xác nhận lại quyền. |
| A6 — “Said to tell…” | Content owner đổi thành “Used to tell…”. Chờ xác nhận lại quyền. |
| A3 — gợi ý đáp án; “politely” | Bộ option giữ nguyên theo quyết định trước. Bổ sung giới hạn “politely” vào packet §1. Publisher cần ghi quyết định. |
| A4 — feedback | Giữ nguyên theo quyết định trước. |
| A5, A8 | Không cần sửa; khi nhập CMS dùng đúng ký tự nháy như packet. |
| B1 — tên Mina cố định | Bổ sung giới hạn vào packet §1. |
| B2 — Notice | Đổi nhãn thành “You ask whether…”, thêm dòng “You don't add さん to your own name.” Notice vẫn là đề xuất, cần xác nhận quyền riêng khi xây. Chưa có nguồn Irodori L3 cho `こちら` (đã ghi từ trước). |
| B3 — sense trùng khi có nhiều pair | Giữ ghi chú “cần quyết định trước pair thứ hai”. |
| B4 — xác nhận quyền là lời tự khai qua phiên agent | Đúng; packet ghi nguyên văn và nguồn của xác nhận. Publisher người thật vẫn bắt buộc trước learner thật. |
| B5 — độ gần nguồn của `contextJapanese` | Bản mới không còn khung câu của nguồn. |
| B6 — tiêu đề packet | Đổi thành “Self-introduction (N5 đề xuất)”. |

Chờ Content owner xác nhận lại quyền (lần 3) cho hai trường pair, rồi chạy AI review lần 3 trên SHA mới theo ADR 0008.
