# AI review — packet N5 blob `e87ff0a` — 07/12/2026

Theo [ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md). Đây là **AI review**, không phải duyệt Publisher.

## Điều kiện chạy và giới hạn độc lập

- Chạy bằng một agent riêng do phiên Claude Code soạn nháp khởi tạo. Agent không nhận lịch sử soạn nháp. Đầu vào: bản sao packet đúng blob `e87ff0a51d19b3bed59ec87992ccf17ebde33d03` (dựng bằng `git cat-file -p`, kiểm `git hash-object`) và prompt nguyên văn từ [ai-review-prompt.md](ai-review-prompt.md).
- Đã yêu cầu model Fable 5.2, nhưng agent tự báo là **Claude Opus 5.5**, trùng model soạn nháp. Không kiểm được model thực sự đã chạy. Agent thấy thông tin môi trường của phiên (ví dụ git user), không thấy lịch sử soạn nháp.
- Vì vậy mức độc lập thấp hơn mức ADR 0008 ưu tiên (model hoặc nhà cung cấp khác). Nên chạy thêm prompt trên model của nhà cung cấp khác.
- Agent không mở nguồn Irodori/Marugoto và không xem code CMS.

## Kết quả nguyên văn

```text
Model và phiên bản: Claude Opus 5.5 (claude-opus-5-5), Anthropic
SHA/blob đã đọc: e87ff0a51d19b3bed59ec87992ccf17ebde33d03. Tôi đã tự tính lại bằng `git hash-object` trên chính file packet và kết quả khớp. Commit 8bf37562… do người giao việc cung cấp, tôi không kiểm. Tôi chỉ đọc packet.md, không mở hai nguồn https (Irodori, Marugoto), không mở liên kết tương đối và không sửa file nào.

A1 — Đạt — Prompt "You are Mina… give your own name politely" chỉ khớp B "ミナです。". A "ミナさんですか。" là câu hỏi. C "こちらはミナさんです。" giới thiệu người thứ ba. Không có option thứ hai đúng. Ghi chú: B là câu rút gọn. Trong buổi gặp thật, người ta thường nói thêm はじめまして／よろしく, nhưng B vẫn đủ để trả lời prompt.
A2 — Đạt — A tự nhiên khi hỏi xác nhận người đối diện (lỗi: hỏi thay vì tự nêu tên). C tự nhiên khi giới thiệu người khác (lỗi: nói về người khác thay vì mình). Cả hai đều đúng ngữ pháp. Điểm nhỏ: người nói đã là Mina mà lại hỏi người kia có phải Mina không thì ngữ cảnh hơi lạ, nhưng câu vẫn là distractor hợp lệ.
A3 — Không đạt — Có ba gợi ý chồng nhau đều chỉ về B: (1) B ngắn nhất; (2) B là option duy nhất không có "さん", nên chỉ cần một quy tắc là loại được cả A và C; (3) pair display "ミナです。" trùng nguyên văn đáp án và có thể lộ qua endpoint pair public. Title "Self-introduction" và cụm "your own name" trong objective/prompt chỉ gợi ý nhẹ, chấp nhận được. Đề xuất: thêm vào revision sau một distractor không có さん nhưng sai hành động, ví dụ "ミナですか。", hoặc làm cho độ dài các option gần nhau hơn. Nếu giữ nguyên bộ option thì Publisher phải ghi rõ đã chấp nhận giới hạn này.
A4 — Đạt (có đề xuất) — Feedback đúng nghĩa và ngắn. Có hai chỗ nên cân nhắc: (1) "introduces Mina to someone else" dễ gây nhầm vì learner chính là Mina, nên viết "introduces another person named Mina to someone"; (2) feedback không nhắc quy tắc "no さん on your own name", trong khi đây chính là dấu hiệu quyết định. Có thể thêm "You don't add さん to your own name." nếu chủ dự án đồng ý đổi câu chữ đã chốt.
A5 — Đạt — "I'm Mina." ↔ "ミナです。" cùng nghĩa trong ngữ cảnh. Reading "ミナです" đúng. Tiếng Anh không thể hiện mức lịch sự です, nhưng đây là điều chấp nhận được khi dịch.
A6 — Đạt (có đề xuất) — Definition EN/JA, usage note, context EN/JA và example "I'm Ken."/"ケンです。" cùng thuộc một sense. Có hai chỗ nên sửa: (1) "Say your name on its own, without さん." có thể bị hiểu là chỉ nói tên, bỏ cả です; đề xuất "Use your name without さん." (2) "私は is usually left out" khẳng định hơi mạnh; đề xuất "is often left out".
A7 — Không đạt — `contextJapanese` "初対面の相手に、自分の名前を伝える場面。" là trường learner thấy, nhưng vượt mức N5. Các từ và kanji vượt mức: 初対面 (対, 面), 相手 (相), 伝える (伝), 場面 (場, 面), và 自分 ở ranh giới N5/N4. Đề xuất: "はじめて会った人に、名前を言うとき。" (会, 人, 名前, 言 đều là N5), hoặc viết toàn bằng kana. Các chuỗi khác đều phù hợp mức N5: 私, です, さん, こちら, か và katakana tên.
A8 — Đạt — Learner copy và các trường pair không lẫn tiếng Việt. "I'm" dùng nháy ASCII thống nhất ở lemma, display và example. Explanation dùng ngoặc kép cong “ ”, chấp nhận được trong văn bản tiếng Anh, nhưng nên chốt một quy ước cho mọi explanation. Có một mục ngoài learner copy, xếp "Cần người quyết": tên hiển thị "nguyendingluong20225878" (ding) khác với git user trong ngữ cảnh phiên này "nguyendinhluong20225878" (dinh). Bằng chứng này nằm ngoài packet. Chủ dự án cần xác nhận chính tả trước khi nhập vào `authorName`/`sourceAuthor`.

B1 — Không đạt — Lập luận về chức năng của A, B, C đúng. "Giới hạn chẩn đoán" về さん và gợi ý độ dài đã được nêu. Packet còn thiếu ba giới hạn: (1) display của pair trùng đáp án, cộng với gợi ý độ dài và さん, nên khả năng đoán đúng không cần hiểu là cao (§1 chỉ nêu riêng độ dài; §3 coi việc trùng display là "chấp nhận được"); (2) B là câu rút gọn, không phải lời tự giới thiệu đầy đủ; (3) nhãn "polite" của B dựa trên です, chưa phân biệt với cách nói khiêm nhường hơn như "ミナと申します". Các trích dẫn Irodori/Marugoto tôi chưa tự kiểm.
B2 — Đạt — Bốn điều kiện học trước khớp đúng các dấu hiệu mà distractor dùng. Ba câu Notice "ケンです。/ケンさんですか。/こちらはケンさんです。" tự nhiên, nhãn vai giao tiếp đúng. Giới hạn: MCQ chỉ đổi tên Ken thành Mina, nên mức "chuyển giao" thấp, gần như nhận lại mẫu. Nên ghi rõ đây là practice nhận diện.
B3 — Đạt (có giới hạn, cần người quyết về dữ liệu) — "I'm [name]" ↔ "[name]です", loại "expression" dùng làm nhãn nội bộ là hợp lý và không lộ ra learner (theo §3, tôi chưa kiểm code). Tuy nhiên, như §3 tự nêu, mỗi pair tên mới tạo thêm một sense trùng nghĩa trên cùng lexeme. Nếu làm nhiều pair như vậy, "một sense" sẽ thành nhiều sense trùng lặp. Cần quyết định trước khi tạo pair thứ hai.
B4 — Không đạt — Đủ trường cho cả tám thành phần, và vai trò AI cùng "used only to check usage" được mô tả nhất quán. Có ba lỗi: (1) referenceNote của pair chỉ ghi "Irodori Starter L3-14 and L3-16", trong khi bảng "độ gần với nguồn" ghi `contextJapanese` đối chiếu Irodori L3-1, nên cần thêm L3-1 (và L3-14/16 cho usage note); (2) `sourceVersion` vẫn là placeholder "SHA commit packet, sau khi được phép commit", trong khi packet đã được commit, nên cần điền SHA cụ thể khi nhập; (3) lời xác nhận áp cho blob 2ecd3ca…, còn bản tôi duyệt là e87ff0a…. Packet khẳng định chỉ đổi phần trạng thái và phiếu xác nhận, nhưng tôi không kiểm được. Publisher cần diff hai blob.
B5 — Đạt (chưa đối chiếu nguồn) — Các câu đều là khung ngữ pháp tối thiểu (Xです, Xさんですか, こちらはXさんです) với tên khác, nên rủi ro chép sát thấp. Riêng `contextJapanese` và usage note thì tôi không kiểm được độ gần vì không mở nguồn.
B6 — Đạt — "N5 đề xuất" được ghi rõ là "ước lượng nội bộ… không chứng nhận trình độ", có nói Irodori/Marugoto dùng thang khác, và không có chuỗi learner nào nhắc N5. Packet không trình bày nhãn này như chứng nhận hay khóa học hoàn chỉnh ở đâu.

Tóm tắt:
  Pair: Cần sửa
  Unit/MCQ: Cần sửa
  Các thay đổi bắt buộc trước khi dùng:
  1. Viết lại `contextJapanese` ở mức N5, ví dụ "はじめて会った人に、名前を言うとき。". Trường này cần provenance và xác nhận quyền lại.
  2. Thêm Irodori L3-1 vào referenceNote của pair cho khớp bảng độ gần nguồn.
  3. Điền `sourceVersion` bằng SHA thật.
  4. Diff blob 2ecd3ca… với e87ff0a… để chứng minh learner copy và giá trị pair không đổi sau lần xác nhận, hoặc xin xác nhận lại trên blob mới.
  5. Content owner xác nhận chính tả tên hiển thị ("ding" hay "dinh").
  6. Publisher ghi rõ quyết định về việc B bị lộ qua độ dài, qua さん và qua pair display. Nếu không chấp nhận thì thêm distractor không có さん, ví dụ "ミナですか。".
  Nên sửa (không bắt buộc): usage note "Say your name on its own" thành "Use your name without さん" và "usually" thành "often"; feedback C ghi "another person named Mina"; thêm quy tắc さん vào feedback.
  Giới hạn của bản review này: Tôi không mở Irodori/Marugoto, nên không kiểm được trích dẫn bài/trang, độ gần câu chữ hay việc có こちら trong Irodori. Tôi không xem CMS, API hay code, nên các khẳng định về V3/V4/V7, việc lemma không lộ ra ngoài và quy tắc chuẩn hóa lemma đều chưa được kiểm. Tôi không có blob 2ecd3ca… để so sánh. Đánh giá mức N5 dựa trên hiểu biết chung về các danh sách không chính thức, vì JLPT không công bố danh sách chính thức. Tôi không phải người bản ngữ tiếng Nhật, nên độ tự nhiên cần Publisher JA xác nhận.
```

## Xử lý của agent soạn nháp và Content owner (07/12/2026)

| Mục | Xử lý |
|---|---|
| A3, B1.1 — gợi ý đáp án (độ dài, `さん`, pair display) | Content owner giữ bộ option, chấp nhận giới hạn; ghi ở packet §1. Publisher cần ghi quyết định. |
| A4 — feedback | Content owner giữ nguyên câu chữ; ghi ở packet §1. |
| A6 — usage note | Content owner đổi: “Use your name without さん. … 私は is often left out.” Chờ xác nhận lại quyền. |
| A7 — `contextJapanese` vượt N5 | Content owner đổi: `はじめて会った人に、名前を言うとき。` Chờ xác nhận lại quyền. Bảng độ gần nguồn ghi cụm thông dụng trùng Irodori L3-1. |
| A8 — chính tả tên | `nguyendingluong20225878` khớp tên tài khoản GitHub chủ repo và là giá trị Content owner đã chọn; git `user.name` trên máy là `nguyendinhluong20225878`. Giữ “ding”. |
| B1.2–B1.3, B2, B3 — giới hạn chưa nêu | Đã bổ sung vào packet §1–§3. |
| B4.1 — `referenceNote` của pair | Thêm Irodori L3-1. |
| B4.2 — `sourceVersion` | Đổi thành blob packet được xác nhận lần cuối, ghi ở phiếu §5. |
| B4.3 — blob đã xác nhận khác blob đã review | Dựng lại blob `2ecd3ca` (hash khớp) từ bản sao trước đó và so với `e87ff0a`: learner copy và giá trị pair không đổi; tám hàng provenance chỉ đổi hai cột quyền. |
| B5 | Không cần sửa. |

Content owner xác nhận lại quyền cho hai trường đã sửa của pair ngày 07/12/2026 trên blob `6e4463a`, không có ngoại lệ (packet §5). Bước kế tiếp theo ADR 0008: chạy lại AI review trên SHA mới, rồi Content owner ký kết luận.
