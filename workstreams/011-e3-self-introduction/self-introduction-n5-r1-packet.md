# Self-introduction (N5 đề xuất) — packet revision 1

**Trạng thái.** AI soạn bản nháp đầu ngày 07/12/2026. Chủ dự án đã chọn hướng nội dung: mục tiêu, prompt, ba option, feedback, mô hình pair và bước Notice đề xuất. Bản này đã biên tập theo các lựa chọn đó. **Giá trị đã chọn:** tên hiển thị `nguyendingluong20225878`, attribution `JaLish`, mã nội bộ `JALISH-ORIGINAL`. Ngày 07/12/2026, Content owner `nguyendingluong20225878` xác nhận quyền sử dụng, sửa và phân phối trong JaLish cho mọi thành phần và toàn bộ pair, không có ngoại lệ, sau khi đọc packet blob `2ecd3ca705b6a76f7405b9de6523febaf3254525` ([§5](#5-phiếu-xác-nhận-của-content-owner)). `sourceKind=original` và `rightsBasis` vì vậy được áp cho cả tám thành phần. Sau [AI review](ai-review-2026-12-07-e87ff0a.md) theo ADR 0008, hai trường của pair (`contextJapanese`, `usageNoteEnglish`) được sửa. Content owner xác nhận lại quyền cho hai trường này ngày 07/12/2026 trên blob `6e4463a7f7dcc3482b0a542201eeafb50babf695`, không có ngoại lệ ([§5](#5-phiếu-xác-nhận-của-content-owner)). Bảy thành phần unit không đổi và giữ xác nhận lần 1. Sau [AI review lần 2](ai-review-2026-12-07-b7c26cc.md), hai trường pair (`contextJapanese`, `englishDefinition`) được sửa tiếp. Content owner xác nhận lại quyền cho hai trường này ngày 07/12/2026 trên blob `a27d353273920aea5da58b736586cf712c83d47b` bằng một câu ngắn, không nêu ngoại lệ (lần 3, [§5](#5-phiếu-xác-nhận-của-content-owner)). [AI review lần 3](ai-review-2026-12-07-e6312e8.md) đánh giá câu này chưa nêu rõ phạm vi, nên quyền của hai trường này **chờ câu xác nhận nêu rõ phạm vi** trước khi nhập DB thử. **Chưa có Publisher duyệt**: Publisher EN/JA khác tác giả vẫn phải duyệt riêng pair rồi unit. Chưa tạo CMS revision và chưa publish. Chưa có pair revision, unit revision hay ID nào trong CMS. Packet không đi vào catalog learner hay DB người dùng. Theo [hướng dẫn Content](../../content/README.md), packet chỉ được commit sau khi nguồn và quyền có xác nhận; điều kiện này đã đạt ngày 07/12/2026.

| Mục | Nội dung |
|---|---|
| Unit và chiều học | Self-introduction · Japanese through English (JA←EN) |
| Mức | **N5 đề xuất**: ước lượng nội bộ. Một MCQ không phải unit hay khóa N5 hoàn chỉnh và không chứng nhận trình độ. |
| Mục tiêu duy nhất | Given a first-meeting scenario, choose the polite Japanese sentence that gives your own name. |
| Activity duy nhất | `single_choice` · ba lựa chọn · một đáp án · practice nhận diện trong ngữ cảnh đọc |
| Pair mà MCQ kiểm | Một sense: cách nói tên của chính mình khi tự giới thiệu, không gắn riêng với nhân vật Mina. Xem [§3](#3-pair-đề-xuất). |
| Điều kiện học trước | `[name]です`, `さん`, `か`, `こちら`. Xem [§2](#2-điều-kiện-học-trước-và-bước-notice). MCQ là **practice**, không phải bài học độc lập. |

## 1. Nội dung learner

Learner copy chỉ dùng tiếng Anh và tiếng Nhật; không có bản dịch tiếng Việt.

### Trước khi nộp (learner GET)

| Thành phần CMS | Câu chữ |
|---|---|
| `titleEn` | Self-introduction |
| `objectiveEn` | Given a first-meeting scenario, choose the polite Japanese sentence that gives your own name. |
| `promptEn` | You are Mina. You have just met someone. What do you say to give your own name politely? |
| option thứ tự 0 (A) | ミナさんですか。 |
| option thứ tự 1 (B, đúng) | ミナです。 |
| option thứ tự 2 (C) | こちらはミナさんです。 |

Chữ A/B/C chỉ dùng khi biên tập. CMS lưu `option_text` không kèm nhãn và giữ thứ tự theo danh sách gửi lên. A giữ dấu `。` cho nhất quán trong packet.

**Những gì learner thấy trước ACK.** Learner thấy title, objective, prompt tiếng Anh, ba option tiếng Nhật và chuỗi `attribution` công khai. Trước ACK, response và UI **không** lộ đáp án đúng, `isCorrect`, explanation hay provenance nội bộ (`authorName`, `referenceNote`, `rightsBasis`, `licenseCode`).

**Rà gợi ý đáp án.** Prompt tiếng Anh không nhắc `さん`, `か` hay `こちら` và không mô tả hình thức câu. Ba option cùng dùng tên Mina và cùng kết thúc bằng `です`/`ですか`. “politely” không phân biệt vì cả ba câu đều lịch sự. “give your own name” là hành động giao tiếp cần đo. Giới hạn: có ba gợi ý cùng chỉ về B: (1) B ngắn nhất; (2) B là option duy nhất không có `さん`; (3) display của pair là `ミナです。`, trùng đáp án, và có thể thấy qua endpoint pair public. Learner vì vậy có thể chọn đúng mà không hiểu hành động giao tiếp. **Quyết định 07/12/2026 sau AI review:** Content owner giữ bộ option cho revision này vì mục tiêu là practice nhận diện, và chấp nhận giới hạn trên. Revision sau nên cân nhắc thêm một distractor không có `さん` nhưng sai hành động, ví dụ `ミナですか。`. Publisher cần ghi rõ có chấp nhận giới hạn này hay không.

### Sau ACK (`explanationEn`)

> “ミナです。” gives your own name politely. “ミナさんですか。” asks whether the other person is Mina. “こちらはミナさんです。” introduces Mina to someone else.

Câu chữ khớp nguyên văn lựa chọn của chủ dự án. Feedback không giải thích việc lược `私は`. AI review đề xuất ghi C là “introduces another person named Mina to someone else” và thêm quy tắc không gắn `さん` sau tên mình. Content owner quyết định giữ nguyên câu chữ ngày 07/12/2026.

### Vì sao chỉ B đúng, và A, C là hai lỗi khác nhau

| Option | Chức năng thật | Lỗi khi chọn | Dấu hiệu |
|---|---|---|---|
| B `ミナです。` | Người nói nêu tên mình bằng câu khẳng định lịch sự. Chủ ngữ “tôi” hiểu từ ngữ cảnh. | — | Tên không kèm `さん`, không có `か`. |
| A `ミナさんですか。` | Hỏi xác nhận người đối diện có phải Mina không. | Nhầm hành động: hỏi thay vì tự nêu tên. | `か` tạo câu hỏi; `さん` gắn sau tên người khác, không dùng cho tên mình. |
| C `こちらはミナさんです。` | Giới thiệu một người tên Mina với người khác. | Nhầm đối tượng: giới thiệu người khác thay vì chính mình. | `こちらは` chỉ người được giới thiệu; `さん` cho thấy đó không phải người nói. |

Prompt cố định người nói là Mina và hành động là nói tên mình, nên chỉ B đúng. A và C là câu tự nhiên trong tình huống riêng của chúng, nên là distractor hợp lệ chứ không phải câu sai ngữ pháp.

**Giới hạn chẩn đoán.** A và C cùng có `さん`. Learner chỉ cần quy tắc “không gắn `さん` sau tên mình” là loại được cả hai, nên câu hỏi không tách được lỗi về `か` với lỗi về `こちら`. Feedback vẫn giải thích riêng từng câu. Muốn đo riêng hai lỗi thì cần câu hỏi khác ở revision sau.

**Giới hạn khác.** B `ミナです。` là cách tự giới thiệu rút gọn; trong buổi gặp thật thường kèm `はじめまして` hay `よろしくお願いします`. “Politely” ở đây dựa trên `です`; câu hỏi không phân biệt với cách nói khiêm nhường hơn như `ミナと申します`, vốn ngoài phạm vi N5 đề xuất. Từ “politely” có thể khiến người mới tưởng `さん` là dấu hiệu lịch sự và chọn A hoặc C. Tên Mina cố định ở cả vai và option, nên câu hỏi chủ yếu đo việc nhận ra khung câu, không đo việc tự nêu một tên khác.

### Ghi chú biên tập (không hiển thị cho learner)

- Khi tự giới thiệu, ngữ cảnh đã cho biết người nói đang nói về mình nên `私は` thường được lược; `ミナです。` tự nhiên hơn `私はミナです。`. Đối chiếu Irodori Starter L3-14. Câu hỏi không kiểm cấu trúc `私は`.
- Nhãn N5: Irodori Starter ghi mức 入門, Marugoto Elementary 1 ghi A2 theo JF Standard; đây là thang khác, không phải bằng chứng N5. JLPT không công bố danh sách từ vựng/ngữ pháp chính thức theo cấp. “N5 đề xuất” chờ reviewer.

## 2. Điều kiện học trước và bước Notice

Distractor dùng `さん`, `か` và `こちら`. Learner chưa học các dấu hiệu này sẽ phải đoán, và câu hỏi sẽ đo kiến thức chưa được dạy thay vì mục tiêu.

**Điều kiện học trước.** Trước MCQ, learner cần nhận ra: (1) `[name]です` để nói tên mình; (2) `さん` gắn sau tên người khác, không dùng cho tên mình; (3) `…か` tạo câu hỏi; (4) `こちらは…` dùng khi giới thiệu một người khác.

Đối chiếu: Irodori Starter bài 3 có `[name]です` (L3-3, L3-14), `か` và `さん` (L3-16). `こちらは…さんです` có ở Marugoto Elementary 1 A2, Lesson 14, Can-do 37. Các trang Irodori L3 đã đọc (L3-1–3, L3-14–16) không có `こちら`; chưa rà toàn bài.

**Phương án đã chọn: một bước đọc ngắn “Notice” trước practice.** Đây là đề xuất cho một PR nội dung/UI sau. Lượt này không thêm activity hay schema, vì V7 chỉ cho một activity `single_choice` mỗi unit revision và unit chưa có trường nội dung đầu vào. Câu mẫu dùng tên Ken để MCQ không phải nhận lại đúng câu đã đọc. Mức chuyển giao thấp, vì MCQ chỉ đổi tên Ken thành Mina; đây là practice nhận diện, không phải bài vận dụng. Nhãn vai giao tiếp viết bằng tiếng Anh:

| Câu mẫu | Nhãn vai giao tiếp |
|---|---|
| ケンです。 | You say your own name. |
| ケンさんですか。 | You ask whether the other person is Ken. |
| こちらはケンさんです。 | You introduce Ken to someone else. |
| — | You don't add さん to your own name. |

Bước này cần contract riêng (trường hoặc activity type, OpenAPI, migration, UI) qua workstream và ADR trước khi code. Câu chữ của Notice cũng cần provenance và xác nhận quyền như các thành phần khác khi được đưa vào CMS. Cho tới khi có bước Notice hoặc một unit trước dạy tương đương, **không coi MCQ là bài học độc lập cho learner thật**. Fixture và DB thử vẫn dùng được cho kiểm kỹ thuật.

## 3. Pair đề xuất

**Contract hiện hành.** `POST /api/v1/cms/units` cần `pairRevisionId`. Activity chỉ approve được khi pair revision đã `published` và pair chưa archive (V7; service trả `409 PAIR_REVISION_NOT_PUBLISHED`). Pair approve/publish cần ít nhất một example và nguồn được Publisher **khác tác giả** xác nhận quyền (V3/V4, `rightsConfirmed`). Vì vậy pair phải đi hết draft → in_review → approved → published trước khi unit được approve.

**Mô hình.** Một sense là cách nói tên của chính mình. Lemma dùng ký hiệu `[name]` chỉ như **nhãn biên tập nội bộ**. Lexeme vì vậy dùng lại được cho mọi tên và không gắn với nhân vật Mina. Display và reading trả cho learner dùng câu cụ thể, không chứa `[name]`. Example dùng tên khác (Ken) để cho thấy tên thay đổi được.

**Giới hạn.** CMS chưa biểu diễn được template hay slot: `[name]` chỉ là chuỗi trong `lexemes.lemma`, CMS không thay thế hay kiểm tra nó. Pair này phục vụ lát cắt đầu. Nếu sau này cần biến tên động hoặc ôn mẫu tổng quát, cần đề xuất contract riêng. Không coi tính năng đó là đã có.

| Trường request `ContentService.Create` | Cột lưu | Giá trị đề xuất |
|---|---|---|
| `englishLemma` | `lexemes.lemma` (en) | `I'm [name]` |
| `japaneseLemma` | `lexemes.lemma` (ja) | `[name]です` |
| `partOfSpeech` | `lexemes.part_of_speech` (cả hai) | `expression` |
| `englishDefinition` | `senses.definition_en` của sense EN, và `pair_revisions.definition_en` | Used to tell someone your own name, for example when you meet them for the first time. |
| `japaneseSenseDefinition` | `senses.definition_en` của sense JA (viết bằng tiếng Anh) | A polite way to state your own name: your name followed by です. You do not add さん to your own name. |
| `displayEnglish` | `pair_revisions.display_en` | I'm Mina. |
| `displayJapanese` | `pair_revisions.display_ja` | ミナです。 |
| `japaneseReading` | `pair_revisions.reading_ja` | ミナです |
| `usageNoteEnglish` | `pair_revisions.usage_note_en` | Use your name without さん. When it is clear that you are talking about yourself, 私は is often left out. |
| `contextEnglish` | `pair_revisions.context_en` | Meeting someone for the first time and telling them your name. |
| `contextJapanese` | `pair_revisions.context_ja` | はじめての人に、名前を言います。 |
| `exampleEnglish` | `example_pairs.english_sentence` | I'm Ken. |
| `exampleJapanese` | `example_pairs.japanese_sentence` | ケンです。 |
| `sourceKind` | `content_sources.kind` | `original` · lần 1–2 đã xác nhận; lần 3 chờ câu xác nhận nêu rõ phạm vi (§5) |
| `sourceUrl` | `content_sources.source_url` | để trống (chỉ bắt buộc khi `external`) |
| `sourceAuthor` | `content_sources.author_name` | `nguyendingluong20225878` · giá trị đã chọn |
| `sourceVersion` | `content_sources.source_version` | `packet-blob:a27d353273920aea5da58b736586cf712c83d47b` (blob được Content owner xác nhận lần cuối, §5) |
| `licenseCode` | `content_sources.license_code` | `JALISH-ORIGINAL` · giá trị đã chọn |
| Căn cứ quyền của pair | Không có cột; Publisher xác nhận bằng `rightsConfirmed` khi approve | Xác nhận lần 1 ngày 07/12/2026; xác nhận lại cho `contextJapanese` và `usageNoteEnglish` đã sửa cùng ngày trên blob `6e4463a` (§5); xác nhận lại lần 3 cho `contextJapanese` và `englishDefinition` sửa sau AI review lần 2, cùng ngày trên blob `a27d353`, bằng câu ngắn; chờ câu xác nhận nêu rõ phạm vi (§5). `rightsConfirmed` của Publisher vẫn mở. |

Ghi chú:

- Không điền UUID, `pairRevisionId`, source ID hay trạng thái. Server sinh các giá trị này khi tạo draft.
- Lexeme unique theo `(language_code, normalized_lemma, part_of_speech)`. Lemma `[name]` là một chuỗi cố định, nên pair cho tên khác sau này sẽ dùng lại cùng lexeme.
- `create` không nhận reading của example: `example_pairs.japanese_reading` để trống. `ケンです。` là katakana nên không cần reading riêng.
- Pair chỉ có **một** nguồn chung cho mọi trường và không có `referenceNote`. Nguồn dùng để kiểm cách dùng (Irodori, Marugoto) chỉ ghi trong packet/PR. Không nhập chúng vào `content_sources` như nguồn `external`, vì chúng không phải học liệu được nhập.
- Display `ミナです。` trùng đáp án B: pair là đúng cách nói mà MCQ kiểm. Endpoint pair public có thể cho learner thấy câu này trước MCQ. Với vai trò học trước rồi luyện, điều này chấp nhận được.
- Định nghĩa, usage note và context đều mô tả cùng một sense: nói tên của chính mình khi gặp lần đầu.

**Rà nhất quán lemma ↔ display ↔ reading ↔ example (07/12/2026).**

| Kiểm | Kết quả | Xử lý |
|---|---|---|
| Lemma mẫu và display cụ thể | Lemma `I'm [name]`/`[name]です` là nhãn nội bộ của cách nói. Display `I'm Mina.`/`ミナです。` là một ví dụ cụ thể của đúng cách nói đó. Example `I'm Ken.`/`ケンです。` cho thấy tên thay đổi được. Không có mâu thuẫn nghĩa. | Giữ. |
| Reading | `ミナです` khớp display bỏ dấu câu. Display toàn katakana/kana nên reading trùng chữ. | Giữ, không thêm `。` vào reading. |
| `[name]` có lộ ra learner không | `detail` và `search` chỉ đọc `display_en`, `display_ja`, `reading_ja`, `definition_en`, `usage_note_en`, `context_en`, `context_ja` và example; search khớp display và definition. `lexemes.lemma` không có trong response public. | Không cần sửa. |
| Publisher có thấy lemma không | `GET /api/v1/cms/revisions/{id}` (review) cũng không trả lemma, `partOfSpeech` hay định nghĩa sense JA. | Thêm vào checklist §6: Publisher rà ba trường này trong packet/PR. |
| Tái sử dụng sense | `create` dùng lại lexeme nếu trùng lemma và loại, nhưng luôn tạo **sense mới** cho mỗi pair. “Một sense” vì vậy đúng trong pair này; pair cho tên khác sau này sẽ có sense riêng cùng lexeme, tức nhiều sense trùng nghĩa. | Ghi giới hạn; không đổi contract trong lượt content. **Cần quyết định trước khi tạo pair thứ hai** cho cùng cách nói. |
| Dấu nháy | `I'm` dùng nháy ASCII `'` ở lemma, display và example. Chuẩn hóa lemma chỉ đổi chữ thường, nên nháy cong `’` sẽ tạo lexeme khác. | Giữ nháy ASCII nhất quán khi nhập. |

## 4. Provenance theo thành phần CMS

**Ràng buộc.** V7 chỉ nhận `source_kind = 'original'` cho provenance unit; giá trị khác bị từ chối với `400 ORIGINAL_CONTENT_ONLY`. Mọi trường bắt buộc, không rỗng, tối đa 2000 ký tự. Activity approve cần đủ `title`, `objective`, `prompt`, `explanation` và một hàng `option:<uuid>` (server sinh) cho mỗi option.

**Tên hiển thị `nguyendingluong20225878`.** Đây là tên hiển thị công khai chủ dự án chọn cho `authorName` và `sourceAuthor`, không phải tên pháp lý và không được suy ra thành tên pháp lý.

**Mã nội bộ `JALISH-ORIGINAL`.** Đây là mã quyền nội bộ của JaLish. Mã chỉ được gán cho thành phần mà Content owner đã xác nhận JaLish có quyền sử dụng, sửa và phân phối trong sản phẩm JaLish. Đây **không phải** giấy phép mở hay giấy phép công khai có sẵn, không cấp quyền nào cho bên thứ ba và không tự động xác nhận quyền: ghi mã này không thay cho lời xác nhận ở §5.

**Attribution `JaLish`.** Learner GET trả attribution trước submit, và UI hiển thị trong “Credits”. Mọi thành phần unit dùng cùng chuỗi `JaLish`, kể cả ba option, để attribution không gợi đáp án.

**`rightsBasis`.** Áp cho cả tám thành phần theo xác nhận ngày 07/12/2026 ở §5, không có ngoại lệ:

> Content owner nguyendingluong20225878 confirmed on 2026-12-07 that JaLish may use, modify and distribute this component. Drafted with AI assistance and accepted by the content owner; no external text or assets imported.

Trạng thái trong bảng: **giá trị đã chọn** là lựa chọn của chủ dự án. **Đã xác nhận 07/12/2026** là phần dựa trên lời xác nhận quyền ở §5. Xác nhận của Content owner không thay cho Publisher độc lập.

| Thành phần | Nguồn gốc bản nháp | `referenceNote` | `authorName` | `attribution` | `licenseCode` | `sourceKind` | `rightsBasis` |
|---|---|---|---|---|---|---|---|
| `title` | Tên unit trong workstream 011 | Drafted with AI assistance from the unit name in JaLish workstream 011. No external text or assets imported. | `nguyendingluong20225878` · giá trị đã chọn | `JaLish` · giá trị đã chọn | `JALISH-ORIGINAL` · giá trị đã chọn | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| `objective` | AI đề xuất từ mục tiêu workstream | Drafted with AI assistance from the goal in JaLish workstream 011. No external text or assets imported. | như trên | như trên | như trên | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| `prompt` | AI soạn tình huống; Mina là nhân vật giả định | Drafted with AI assistance. The scenario and the name Mina are fictional. No external text or assets imported. | như trên | như trên | như trên | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| `explanation` | AI soạn nháp; câu chữ cuối do chủ dự án chọn | Drafted with AI assistance; final wording chosen by the content owner. Japan Foundation materials (Irodori Starter L3-14 and L3-16; Marugoto Elementary 1 A2 Can-do 37) were used only to check usage. No text or assets imported. | như trên | như trên | như trên | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| `option:` A `ミナさんですか。` | AI đề xuất distractor | Drafted with AI assistance. Japan Foundation material (Irodori Starter L3-16) was used only to check usage. No text or assets imported. | như trên | như trên | như trên | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| `option:` B `ミナです。` | AI đề xuất đáp án | Drafted with AI assistance. Japan Foundation material (Irodori Starter L3-14) was used only to check usage. No text or assets imported. | như trên | như trên | như trên | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| `option:` C `こちらはミナさんです。` | AI đề xuất distractor | Drafted with AI assistance. Japan Foundation material (Marugoto Elementary 1 A2 Can-do 37) was used only to check usage. No text or assets imported. | như trên | như trên | như trên | `original` · đã xác nhận 07/12/2026 | Câu `rightsBasis` ở trên · đã xác nhận 07/12/2026 |
| Pair (một nguồn chung cho mọi trường) | AI đề xuất theo mô hình chủ dự án chọn | Không có cột trong CMS; ghi trong packet/PR: Drafted with AI assistance. Japan Foundation material (Irodori Starter L3-1, L3-14 and L3-16) was used only to check usage. No text or assets imported. | `sourceAuthor` `nguyendingluong20225878` · giá trị đã chọn | — (pair không có trường attribution) | `JALISH-ORIGINAL` · giá trị đã chọn | `original` · lần 3 chờ câu nêu rõ phạm vi | Xác nhận lần 3 cho `contextJapanese` và `englishDefinition` trên blob `a27d353` bằng câu ngắn, chờ câu nêu rõ phạm vi (§5); lần 2 trên blob `6e4463a`; Publisher khác tác giả còn phải xác nhận bằng `rightsConfirmed` khi approve |

Mỗi `referenceNote` dưới 2000 ký tự. `referenceNote` chỉ hiện trong review CMS, không trả cho learner. Câu đề xuất tách “nguồn kiểm cách dùng” khỏi “nguồn học liệu được nhập”.

**Thứ tự nhập CMS sau khi có xác nhận.** CMS bắt buộc đủ mọi trường provenance khi tạo draft và V7 chỉ nhận `original`. Vì vậy **không tạo draft** pair hay unit cho tới khi §5 có xác nhận cho đúng thành phần đó. Thành phần bị loại trừ phải viết lại hoặc bỏ khỏi revision trước khi tạo draft.

### Độ gần với nguồn tham khảo

| Câu packet | Nguồn gần nhất | Đánh giá |
|---|---|---|
| `ミナです。`, `ケンです。` | Irodori L3-14 `[name]です` | Khung câu do ngữ pháp quy định; tên và tình huống khác. Không thêm chuỗi `はじめまして。… よろしくお願いします。` để không lặp trình tự hội thoại mẫu của nguồn. |
| `ミナさんですか。`, `ケンさんですか。` | Irodori L3-16 | Khung câu hỏi cơ bản; không chép ngữ cảnh hay bản dịch. |
| `こちらはミナさんです。`, `こちらはケンさんです。` | Marugoto E1 A2 Can-do 37 | Khung giới thiệu; bỏ chức danh, khác tên. |
| `contextJapanese` `はじめての人に、名前を言います。` | Irodori L3-1 câu hỏi mở bài | Bản 1 dùng kanji vượt N5; bản 2 trùng cụm “はじめて会う人に…とき” của nguồn và dùng thể た/thể từ điển + とき. Bản 3 chỉ dùng thể ます và không còn khung câu của nguồn. |
| Usage note về `さん` và `私は` | Irodori L3-14, L3-16 | Trùng sự kiện ngữ pháp; câu chữ viết độc lập. |

Nguồn kiểm cách dùng (đã mở và đọc trang ngày 07/12/2026; không nhập câu mẫu, bản dịch, audio hay asset): [Irodori Starter bài 3](https://www.irodori.jpf.go.jp/assets/data/starter/pdf/X_L03.pdf) L3-1–3, L3-14–16 · [Marugoto Elementary 1 A2, Activities/Lesson review](https://marugoto.jpf.go.jp/assets/docs/download/elementary1_a/MarugotoElementary1ActivitiesLessonReview_EN.pdf) trang 5, Can-do 37. Marugoto chỉ dùng để đối chiếu cách nói. Hai nguồn không chứng nhận mức N5. Ba repo trong [báo cáo tham khảo](../../docs/research/reference-repos-audit.md) chỉ đóng góp cấu trúc luồng.

## 5. Phiếu xác nhận của Content owner

**Giá trị đã chọn (07/12/2026):** `authorName`/`sourceAuthor` = `nguyendingluong20225878` (tên hiển thị công khai) · `attribution` = `JaLish` cho mọi thành phần unit · `licenseCode` = `JALISH-ORIGINAL` · `referenceNote` như §4.

**Thành phần được xác nhận quyền:** `title` · `objective` · `prompt` · `explanation` · option A `ミナさんですか。` · option B `ミナです。` · option C `こちらはミナさんです。` · toàn bộ pair (lemma, loại, definition EN/JA, display, reading, usage note, context EN/JA, example `I'm Ken.` ↔ `ケンです。`).

**Câu hỏi đã gửi Content owner:**

> Sau khi đọc packet, bạn có xác nhận mình có quyền sử dụng, sửa và phân phối trong JaLish cho title, objective, prompt, explanation, ba option và toàn bộ pair; xác nhận không nhập văn bản/asset từ nguồn ngoài; đồng ý ghi `nguyendingluong20225878`, attribution `JaLish` và mã nội bộ `JALISH-ORIGINAL` không? Nếu có ngoại lệ, nêu rõ thành phần.

| Mục | Ghi nhận |
|---|---|
| Lời xác nhận nguyên văn | “Tôi đã đọc packet N5 hiện tại (blob 2ecd3ca705b6a76f7405b9de6523febaf3254525). Tôi nhận trách nhiệm biên tập và xác nhận mình có quyền sử dụng, sửa, phân phối trong JaLish đối với title, objective, prompt, explanation, ba option và toàn bộ pair được liệt kê ở §5. Nội dung có AI hỗ trợ soạn nháp; tôi xác nhận không nhập văn bản hoặc asset từ các nguồn tham khảo bên ngoài. Không có ngoại lệ. Dùng nguyendingluong20225878 làm tên hiển thị, attribution JaLish và mã nội bộ JALISH-ORIGINAL.” |
| Người xác nhận | Content owner, tên hiển thị `nguyendingluong20225878`; lời xác nhận gửi trong phiên làm việc với agent |
| Ngày xác nhận | 07/12/2026 |
| Bản packet đã đọc | blob `2ecd3ca705b6a76f7405b9de6523febaf3254525` |
| Ngoại lệ (thành phần, lý do) | Không có |
| Thành phần được áp `sourceKind=original` và `rightsBasis` | Cả tám: `title`, `objective`, `prompt`, `explanation`, option A, option B, option C, toàn bộ pair |

Agent ghi lại xác nhận trên, không xác nhận thay. Ngay sau lần ghi này, packet chỉ đổi trạng thái và phiếu xác nhận; learner copy, giá trị pair và `referenceNote` giữ nguyên so với blob đã đọc (kiểm lại bằng cách dựng lại blob `2ecd3ca` và so với `e87ff0a`). Content owner xác nhận quyền, nhưng **không** thay cho Publisher EN/JA khác tác giả: Publisher vẫn duyệt riêng pair rồi unit theo §6. Chưa tạo CMS revision, chưa publish.

### Xác nhận lại sau AI review (lần 2)

[AI review](ai-review-2026-12-07-e87ff0a.md) trên blob `e87ff0a` đề xuất sửa. Content owner quyết định ngày 07/12/2026: (1) đổi `contextJapanese`; (2) đổi `usageNoteEnglish`; (3) giữ feedback; (4) giữ bộ option và chấp nhận giới hạn gợi ý đáp án. Ngoài hai trường của pair, các thay đổi chỉ là ghi chú biên tập, giới hạn và `referenceNote`/`sourceVersion` nội bộ.

| Trường pair đã sửa | Trước | Sau |
|---|---|---|
| `contextJapanese` | 初対面の相手に、自分の名前を伝える場面。 | はじめて会った人に、名前を言うとき。 |
| `usageNoteEnglish` | Say your name on its own, without さん. When it is clear that you are talking about yourself, 私は is usually left out. | Use your name without さん. When it is clear that you are talking about yourself, 私は is often left out. |

**Câu hỏi xác nhận lại:**

> Sau khi đọc hai trường đã sửa của pair, bạn có xác nhận mình có quyền sử dụng, sửa và phân phối trong JaLish cho `contextJapanese` và `usageNoteEnglish` mới, không nhập văn bản/asset từ nguồn ngoài, và giữ `nguyendingluong20225878`, `JALISH-ORIGINAL` cho pair không? Nếu có ngoại lệ, nêu rõ.

| Mục | Ghi nhận |
|---|---|
| Lời xác nhận lại nguyên văn | “Tôi đã đọc hai trường đã sửa của pair (blob 6e4463a) và xác nhận có quyền sử dụng, sửa và phân phối trong JaLish cho contextJapanese và usageNoteEnglish mới; không nhập văn bản/asset từ nguồn ngoài; giữ nguyendingluong20225878 và JALISH-ORIGINAL cho pair. Không có ngoại lệ.” |
| Người xác nhận | Content owner, tên hiển thị `nguyendingluong20225878`; lời xác nhận gửi trong phiên làm việc với agent |
| Ngày | 07/12/2026 |
| Blob packet đã đọc (dùng cho `sourceVersion`) | `6e4463a7f7dcc3482b0a542201eeafb50babf695` |
| Ngoại lệ | Không có |

Agent ghi lại xác nhận, không xác nhận thay. Sau lần ghi này, packet chỉ đổi trạng thái quyền của pair, giá trị `sourceVersion` (metadata nguồn) và phiếu này. Nội dung pair, learner copy và `referenceNote` giữ nguyên so với blob `6e4463a`.

### Xác nhận lại sau AI review lần 2 (lần 3)

[AI review lần 2](ai-review-2026-12-07-b7c26cc.md) trên blob `b7c26cc` (agent tự báo Sonnet 5.5) đề xuất sửa tiếp. Content owner chọn ngày 07/12/2026 theo đề xuất của agent: đổi `contextJapanese` (chỉ thể ます, bỏ khung câu của Irodori L3-1), đổi `englishDefinition`, sửa nhãn Notice và thêm dòng về `さん`. Notice vẫn là đề xuất cho lát cắt sau, chưa vào CMS.

| Trường pair đã sửa | Trước | Sau |
|---|---|---|
| `contextJapanese` | はじめて会った人に、名前を言うとき。 | はじめての人に、名前を言います。 |
| `englishDefinition` | Said to tell someone your own name, for example when you meet them for the first time. | Used to tell someone your own name, for example when you meet them for the first time. |

**Câu hỏi xác nhận lại (lần 3):**

> Sau khi đọc hai trường đã sửa của pair, bạn có xác nhận mình có quyền sử dụng, sửa và phân phối trong JaLish cho `contextJapanese` và `englishDefinition` mới, không nhập văn bản/asset từ nguồn ngoài, và giữ `nguyendingluong20225878`, `JALISH-ORIGINAL` cho pair không? Nếu có ngoại lệ, nêu rõ.

| Mục | Ghi nhận |
|---|---|
| Lời xác nhận lại nguyên văn | “tôi chốt, bạn hoàn thành giúp tôi” — trả lời trực tiếp câu hỏi lần 3 ở trên, ngay sau khi agent trình bày hai trường trước/sau và blob `a27d353`; không nêu ngoại lệ |
| Người xác nhận | Content owner, tên hiển thị `nguyendingluong20225878`; lời xác nhận gửi trong phiên làm việc với agent |
| Ngày | 07/12/2026 |
| Blob packet đã đọc (dùng cho `sourceVersion`) | `a27d353273920aea5da58b736586cf712c83d47b` |
| Ngoại lệ | Không nêu |

Agent ghi lại xác nhận, không xác nhận thay. Lời xác nhận lần này ngắn, không nhắc lại từng ý của câu hỏi; agent ghi nguyên văn kèm câu hỏi để Publisher tự đánh giá. AI review lần 3 (B4b) đánh giá câu này chưa nêu rõ phạm vi. Content owner sau đó đề nghị agent xác nhận thay; agent từ chối vì quyền phải do Content owner tự khẳng định. Agent chỉ ghi sự thật mình biết: hai chuỗi mới do agent soạn trong phiên làm việc ngày 07/12/2026 theo đề xuất của chính nó, không chép văn bản hay asset từ nguồn ngoài. Trạng thái: **chờ câu xác nhận nêu rõ phạm vi** của Content owner trước khi nhập DB thử. Sau lần ghi này, packet chỉ đổi trạng thái quyền của pair, giá trị `sourceVersion` và phiếu này. Nội dung pair, learner copy và `referenceNote` giữ nguyên so với blob `a27d353`.

## 6. Checklist Publisher độc lập (pair và unit duyệt riêng)

- [ ] Người duyệt có năng lực EN/JA và khác tác giả revision. Ghi tên, ngày và revision/SHA đã rà.
- [ ] **Pair:** sense EN ↔ JA là cách nói tên của chính mình; definition, usage note, context, display, reading và example nhất quán, không có tiếng Việt; display và reading không chứa `[name]`; quyền nguồn được xác nhận trước khi approve với `rightsConfirmed`. Màn review CMS không hiển thị lemma, `partOfSpeech` và định nghĩa sense JA, nên đối chiếu ba trường này với §3 của packet/PR.
- [ ] **Unit:** đọc prompt theo vai Mina; B là đáp án duy nhất; A và C tự nhiên trong ngữ cảnh riêng và là hai lỗi khác nhau; trước ACK không lộ đáp án, `isCorrect`, explanation hay provenance nội bộ; attribution giống nhau giữa các option.
- [ ] Mỗi thành phần có provenance đủ trường và khớp phiếu xác nhận; thiếu thì trả về draft.
- [ ] Đã có bước Notice hoặc unit học trước tương đương trước khi mời learner thật. [Checklist đầy đủ](review-checklist.md)
