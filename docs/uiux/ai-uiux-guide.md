# Hướng dẫn cho Codex khi thiết kế và triển khai UI/UX JaLish

> **Nguồn cảm hứng:** các ảnh chụp bài [Telos Academy do chủ dự án cung cấp](https://www.facebook.com/share/p/1Lt1WJeZG9/) về Figma, design system, accessibility và brief sáng tạo. Đây là **bản chuyển thể cho Codex + Flutter JaLish**; các tên lệnh `/figma-...` trong ảnh thuộc hệ sinh thái được bài viết mô tả, chưa phải skill hay lệnh đã cài trong repo. Hiện JaLish chưa có file Figma hoặc design system đã duyệt.

## 1. Mục đích và nguồn chân lý

Tài liệu này là hướng dẫn **cho Codex làm công việc UI/UX**, từ hiểu bài toán, thiết kế luồng, dựng màn hình Flutter, kiểm tra khả năng sử dụng đến bàn giao. Nó bổ sung [đặc tả JaLish](../spec/system-spec.md), [sổ tay ADLC](../adlc/jalish-adlc-handbook.md) và [AGENTS.md](../../AGENTS.md). Nếu một quyết định UI làm đổi hành vi nghiệp vụ/API, cập nhật workstream spec và contract trước khi code.

JaLish giúp người Việt đã có nền tảng Anh/Nhật liên kết trực tiếp **nghĩa Anh ↔ nghĩa Nhật trong ngữ cảnh**. UI học không dùng bản dịch tiếng Việt. Giao diện tài khoản, trợ giúp và vận hành có thể dùng tiếng Việt. Learner MVP là Android/iOS; CMS là Flutter Web; Learner Web là giai đoạn sau theo đặc tả §1.

## 2. Quy tắc ưu tiên khi Codex làm UI/UX

1. **Làm rõ việc người dùng cần hoàn thành.** Mỗi màn hình có một hành động chính; yếu tố trang trí không cản đọc, nghe, trả lời và ôn tập.
2. **Đúng nghĩa trước đẹp mắt.** Card phải cho thấy direction EN→JA hoặc JA→EN, sense, ngữ cảnh, reading, ví dụ và trạng thái reveal đúng lúc. Không dùng ví dụ dịch sai chỉ để vừa layout.
3. **Không tạo kỳ vọng sai.** Timeout khi gửi review không có nghĩa thao tác thất bại chắc chắn; không hiện “đã lưu” cho tới khi server xác nhận. Draft/archived không hiện như nội dung published.
4. **Bảo vệ sự tập trung.** Giảm điều hướng thừa trong một phiên học; giữ vị trí và tiến độ khi quay lại. Đừng dùng gamification gây áp lực hoặc che nội dung học.
5. **Hỗ trợ người học ở hai trình độ độc lập.** Không suy luận người giỏi EN cũng giỏi JA. Cho thấy reading và ví dụ theo nhu cầu, giữ font Nhật dễ đọc.
6. **Thiết kế mọi trạng thái.** Loading, empty, error, retry, partial sync, offline, archived, stale version, email pending, rate limit và permission denied đều có cách xử lý.
7. **Accessibility là điều kiện chấp nhận.** Không dựa riêng vào màu, âm thanh hoặc cử chỉ; hỗ trợ TalkBack/VoiceOver, bàn phím CMS, text scale 200% và focus rõ.
8. **Bằng chứng trước Done.** Codex phải chạy widget/accessibility tests phù hợp, xem screenshot ở kích thước yêu cầu và báo điều gì đã/chưa kiểm tra.

## 3. Quy trình UI/UX trong một workstream ADLC

### A. Hiểu yêu cầu

Đọc `intent.md`, `spec.md`, những màn hình liên quan ở đặc tả §12, API contract §7, quy tắc nội dung §1–5 và guide này. Viết ngắn: ai dùng, ngữ cảnh, mục tiêu, dữ liệu đầu vào, action chính, lỗi có thể gặp, định nghĩa thành công.

**Dừng và làm rõ** nếu yêu cầu đổi bất biến học liệu, chấm điểm, lịch ôn, ownership hoặc ý nghĩa “đã lưu”. Không tự thay đổi contract trong mockup rồi ép backend chạy theo.

### B. Vẽ luồng trước giao diện

Với mỗi flow, ghi trigger → màn hình → action → phản hồi → trạng thái server → đường thoát. Chỉ ra main flow và ít nhất các nhánh empty/error/network/auth. Với review: due card → front → reveal → rating → sending → confirmed hoặc stale/timeout. Không cho rating trước reveal.

### C. Thiết kế thông tin và bản mẫu

Tạo wireframe thấp trước, dùng copy thực tế Anh/Nhật có độ dài khác nhau. Sau đó đưa ra 1–2 hướng nhìn có lý do rõ: thứ bậc chữ, khoảng cách, vị trí action và trạng thái. Không tạo nhiều phương án chỉ để “trông có vẻ thiết kế”. Chọn một hướng, ghi quyết định vào workstream hoặc ADR nếu ảnh hưởng toàn app.

### D. Xây design system tối thiểu

Định nghĩa token có tên: màu nền/chữ/primary/feedback, typography cho Latin và Japanese, spacing, radius, elevation, focus, motion. Chỉ đặt giá trị số sau khi thử trên màn hình thật; không biến các giá trị minh họa thành “chuẩn” chưa kiểm chứng. Một component có states enabled, disabled, loading, error và focus phù hợp. Dùng component của Flutter/Material khi đáp ứng nhu cầu; tùy biến có lý do.

**Brief sáng tạo trước khi vẽ:** ghi mục đích màn, cảm giác muốn truyền đạt, giới hạn sản phẩm và một điểm nhận diện. Với JaLish, ví dụ: “Màn ôn tập giúp người học tập trung vào một nghĩa trong ngữ cảnh; yên tĩnh, rõ chữ Nhật, hai chiều minh bạch; không dùng cờ quốc gia hay thẻ mặc định dày đặc”. Brief là đầu vào để chọn hướng nhìn, không phải giấy phép bỏ qua component và accessibility.

**Hợp đồng thiết kế:** khi dự án có token/component đã duyệt, ghi mã token, ý nghĩa, trạng thái và component tương ứng trong một tài liệu hoặc dữ liệu có version. Codex phải đọc nguồn này trước khi tạo màn mới. Không tự đặt màu, spacing hoặc cỡ chữ khác chỉ vì ảnh mẫu trông đẹp. Nếu chưa có design system, tạo một bộ nhỏ từ flow đầu tiên và đưa qua review; chưa cần Figma để bắt đầu.

**Nếu có Figma:** người phụ trách cung cấp URL/file ID, quyền truy cập và frame/component cần làm. Codex đọc layer, variables, component và variants qua công cụ được kết nối; ghi token/component nào dùng, phần nào chưa đọc được. Không suy đoán nội dung canvas từ ảnh preview hoặc tên file. Figma và code phải có một nguồn chuẩn được quyết định rõ; không đồng bộ hai chiều tự động khi chưa có quy tắc xử lý conflict.

### E. Triển khai và kiểm tra

Tạo widget theo feature; tách state/data khỏi presentation theo cấu trúc đã chốt ở E0. Cập nhật widget test cho behavior, golden/screenshot check cho layout có rủi ro, accessibility guideline checks và kiểm thủ công trên thiết bị/emulator. Kiểm ở 320/768/1280 px cho CMS; thiết bị Android/iOS phổ biến cho learner; text scale 100% và 200%. Đối chiếu screenshot thực tế với brief, không đánh dấu pass chỉ vì build xanh.

### F. Bàn giao

PR ghi màn hình/flow đổi, ảnh trước/sau, trạng thái đã kiểm, lệnh test, kết quả, sai khác với đặc tả và vấn đề còn lại. Reviewer trải nghiệm một luồng đầy đủ bằng dữ liệu thật hoặc fixture đại diện.

## 4. Ma trận màn hình tối thiểu

| Màn hình | Mục tiêu và action chính | Các trạng thái phải thiết kế |
|---|---|---|
| Đăng ký/xác minh | Tạo tài khoản, xác minh email | Invalid, pending, expired, resend limit, email provider retry |
| Onboarding | Chọn EN level, JA level, timezone, goal, direction | Chưa hoàn tất, validation, save failure |
| Home | Bắt đầu bài tiếp hoặc due review | 0 due, loading, progress stale, API error |
| Search/Pair | Tìm sense, đọc context, reading, ví dụ, audio nếu có | 0 kết quả, nhiều sense cùng lexeme, cache offline, pair archived |
| Lesson | Học từng section, lưu checkpoint, làm quiz | Resume, stale progress, submission timeout, pass/fail |
| Review | Front → reveal → rating; due hai chiều | 0 due, sending, duplicate retry, 409 stale review, archived, offline chưa lưu |
| History/Profile | Xem tiến độ, timezone/goal, export/delete | Empty, loading, retry, xác thực lại cho action nhạy cảm |
| CMS | Tạo draft, gửi duyệt, xem diff, publish/archive | Validation, conflict, self-approve denied, storage/email error |

Với mỗi màn hình, Codex phải có **state inventory**: tên state, dữ liệu hiển thị, action khả dụng, thông điệp cho người dùng, trigger chuyển state. Trạng thái “trống” không được lẫn với “đang tải”; trạng thái “offline” không được tự nhận đã đồng bộ.

## 5. Chi tiết quan trọng của trải nghiệm học song ngữ

- Hiển thị source language và target language rõ bằng nhãn chữ, ví dụ “English → 日本語”, không chỉ dùng cờ quốc gia. EN/JA là ngôn ngữ, không đồng nhất với quốc tịch.
- Mỗi card dùng **sense trong context**. Nếu cùng một EN lexeme có hai nghĩa, UI phải phân biệt bằng định nghĩa/ngữ cảnh. Không tự gộp pair vì display giống nhau.
- Reading tiếng Nhật phải gắn với đúng từ/ngữ cảnh; không để furigana/kana cắt dòng khó đọc. Kiểm cả kanji, kana, dấu câu, từ dài và nhiều ví dụ.
- Trước reveal, không làm lộ đáp án qua accessibility label, tooltip, animation, preload hiển thị hay nội dung mặt sau của card. API có thể gửi dữ liệu cho self-review theo spec; UI chỉ cho người học thấy sau reveal.
- Rating 1–4 cần nhãn chữ Again/Hard/Good/Easy cùng ý nghĩa dễ hiểu; icon/màu chỉ hỗ trợ. Vị trí nút ổn định để tránh chạm nhầm.
- Khi gửi review, khóa submit lặp ở client để UX rõ ràng, nhưng dựa vào idempotency server để đảm bảo dữ liệu. Retry giữ `eventId` cũ; 409 tải schedule mới rồi yêu cầu người học ôn lại, không tự áp rating cũ.
- Audio là lựa chọn bổ sung; luôn có text tương ứng. Không tự phát audio làm gián đoạn hoặc gây khó khăn cho người đang ở nơi công cộng.
- Thành tích/streak phải là chỉ số hỗ trợ, không che việc người dùng học đúng nghĩa. Không tuyên bố “đã thành thạo” khác định nghĩa sản phẩm ở đặc tả §4.

## 6. Nội dung, copy và microcopy

**Ngôn ngữ:** field học liệu, thẻ, ví dụ, bài tập, giải thích học thuật và phản hồi AI không chứa tiếng Việt. UI tài khoản/vận hành có thể dùng tiếng Việt. Nếu muốn dùng tiếng Việt trong điều hướng học, cần quyết định sản phẩm rõ; không mặc định tất cả nhãn UI đều phải là tiếng Anh.

**Viết copy theo hành động và trạng thái thật:**

| Tình huống | Copy nên nói | Tránh |
|---|---|---|
| 0 card đến hạn | “You’re caught up for now.” + đường về bài học | Màn hình trắng |
| Review đang gửi | “Saving your review…” | “Done” trước ACK |
| Timeout chưa rõ commit | “We couldn’t confirm this review. Retry to check.” | “Review failed” hoặc “Saved” chắc chắn |
| 409 stale review | “This card changed on another device. Review it again to save a new answer.” | Tự áp rating cũ |
| Pair thu hồi | “This card is no longer available.” + hành động quay lại | Tiếp tục cho ôn như bình thường |

Copy ở bảng là **gợi ý UX**, chưa phải bản dịch/chuẩn nội dung xuất bản. Người biên tập cần duyệt copy học tập EN/JA và thuật ngữ sản phẩm. Không dùng thông báo lỗi kỹ thuật thô như `NullReferenceException` hoặc `STALE_REVIEW` làm văn bản chính cho người học.

## 7. Responsive, typography và accessibility

- Thiết kế theo constraints và nội dung, không theo một ảnh chụp cố định. Kiểm màn nhỏ, chữ dài, bàn phím mở, safe area, landscape khi phù hợp và text scale 200%.
- Theo [Flutter accessibility](https://docs.flutter.dev/ui/accessibility), kiểm TalkBack/VoiceOver, nhãn các control, tương phản, vùng chạm và khả năng đọc ở text scale lớn. Flutter khuyến nghị vùng chạm ít nhất 48×48 logical pixels; iOS dùng guideline riêng. Đừng lẫn con số này với tiêu chí WCAG 2.2 AA tối thiểu 24×24 CSS pixels trên web.
- Nhắm tương phản văn bản thường ít nhất 4.5:1 và chữ lớn ít nhất 3:1 theo [Flutter accessibility styling](https://docs.flutter.dev/ui/accessibility/ui-design-and-styling). Đo trên màu thực của trạng thái enabled/focus/error; màu disabled cần đánh giá khả năng hiểu riêng.
- Không khóa text scale hay tràn/cắt tiếng Nhật để giữ layout. Chữ cần wrap; CTA có thể chuyển từ ngang sang dọc. [Apple HIG](https://developer.apple.com/design/human-interface-guidelines/accessibility) khuyến nghị hỗ trợ phóng to văn bản ít nhất 200%.
- CMS Web cần đi bằng bàn phím theo thứ tự logic, có focus thấy được, label cho form và lỗi gắn field. Kiểm screen reader; Flutter Web có semantics cần bật/kiểm trong runtime theo [Flutter Web accessibility](https://docs.flutter.dev/ui/accessibility/web-accessibility).
- Không dùng màu đỏ/xanh làm tín hiệu duy nhất cho đúng/sai. Kèm chữ, icon có nhãn và thông báo có thể đọc. Đừng chỉ dùng âm thanh/haptic để thông báo thành công hoặc lỗi.
- Dùng [Flutter accessibility guideline tests](https://docs.flutter.dev/ui/accessibility/accessibility-testing) cho contrast, target size, labels; kết hợp manual test vì test tự động không phát hiện ngữ cảnh sai hoặc flow khó hiểu.

## 8. Bộ kiểm tra thị giác và hành vi trước PR

Codex phải xem **screenshot của UI chạy thật** sau khi code, gồm trạng thái đại diện: mặc định, empty, error, text scale 200%, offline/stale nếu liên quan. Với CMS, kiểm ở 320/768/1280 px như đặc tả. Đối chiếu:
- Hierarchy: người dùng thấy action chính và nội dung học trước các yếu tố phụ?
- Clipping: chữ Nhật, reading, ví dụ, badge, CTA và thông báo có bị cắt/chồng?
- Consistency: spacing, type, component state và direction có giống các màn khác?
- Design-system drift: màu/type/spacing/component có dùng token đã duyệt? Nếu khác, nêu từng ngoại lệ và lý do; không tự sửa hàng loạt trước khi người phụ trách chọn hướng.
- Feedback: thao tác lưu, retry, reveal, submit và publish có trạng thái quan sát được?
- Accessibility: focus, semantics, contrast, hit target, màn hình 200%?
- Integrity: UI có che đáp án trước reveal, hiển thị đúng revision, không báo đã lưu khi chưa ACK?

Nếu không thể chụp/xem UI trong môi trường hiện tại, ghi giới hạn đó trong PR và giữ visual QA là việc chưa hoàn thành. Không nhận xét “đẹp/chính xác” dựa trên code thuần.

## 9. Prompt mẫu để giao UI/UX cho Codex

### Thiết kế flow, chưa code

```text
Bạn là UI/UX designer cho JaLish. Đọc AGENTS.md,
docs/uiux/ai-uiux-guide.md, workstream <ID> và các section liên quan
của docs/spec/system-spec.md. Thiết kế flow <tên> cho người dùng <vai trò>.
Đầu ra: mục tiêu, main flow, state inventory, edge cases, wireframe mô tả,
copy đề xuất, accessibility checklist và câu hỏi contract còn thiếu.
Không sửa API/data contract hoặc bất biến học liệu.
```

### Triển khai Flutter từ flow đã duyệt

```text
Triển khai màn <tên> theo workstream <ID> và UI/UX guide.
Nêu trước component, state, file dự kiến sửa và test.
Dùng dữ liệu EN/JA có độ dài thật; triển khai loading/empty/error/offline
nếu liên quan. Chạy flutter analyze/test và widget/accessibility tests đã có.
Chụp màn 100% và 200% text scale; kiểm các kích thước theo spec.
Báo lệnh, kết quả, ảnh và giới hạn. Không đánh dấu Done nếu chưa xem UI thật.
```

### Review UI độc lập

```text
Review màn <tên> từ screenshot và flow chạy thật.
Tìm vấn đề về hierarchy, sai sense/direction/revision, lộ đáp án,
trạng thái mạng và lưu dữ liệu, chữ Nhật bị cắt, focus/semantics,
touch target, contrast, text scale 200%. Báo lỗi có cách tái hiện
và mức độ; phân biệt vấn đề bắt buộc sửa với lựa chọn thẩm mỹ.
```

## 10. Definition of Done cho task UI/UX

- Flow và state inventory khớp workstream spec/API.
- Không vi phạm nguyên tắc EN↔JA và không có tiếng Việt trong nội dung học.
- Không lộ đáp án trước reveal hoặc quiz submit; không báo đã lưu trước ACK.
- Layout ổn trên kích thước liên quan và text scale 200%; Nhật/Anh không cắt.
- Component và token bám nguồn thiết kế đã duyệt; báo cáo mọi lệch chuẩn. Nếu chưa có nguồn đó, ghi rõ quyết định thiết kế mới và người review.
- Control có label, focus, vùng chạm, tương phản và phương thức thay thế cho audio/cử chỉ.
- Widget/contract tests cần thiết chạy pass; screenshot/kiểm thủ công được ghi bằng chứng.
- PR nêu ảnh trước/sau, lệnh test, thiết bị/kích thước và giới hạn.
- Reviewer xác nhận rủi ro nghiệp vụ, ngôn ngữ và accessibility liên quan.

## 11. Chuyển các ý trong ảnh Telos Academy sang JaLish

Các ảnh mô tả mười khả năng/skill xoay quanh Figma. Chúng là **gợi ý quy trình**, không chứng minh Codex hiện có các lệnh tương ứng. JaLish chỉ dùng Codex; không cài skill Claude hoặc phụ thuộc Figma khi chưa có nhu cầu và quyền truy cập.

| Ý trong ảnh | Cách áp dụng cho Codex ở JaLish | Thời điểm |
|---|---|---|
| `/frontend-design`: brief sáng tạo trước giao diện | Mỗi task UI ghi mục đích, tông giọng, ràng buộc, điểm nhận diện; thiết kế flow và hierarchy trước khi code. | Ngay |
| `/rad-spacing`: kiểm soát khoảng cách | Dùng spacing tokens đã duyệt, rà padding/gap trong screenshot và code; đề xuất token mới nếu thật sự cần. | Khi có design tokens |
| `/create-voice`: spec VoiceOver/TalkBack/ARIA | Viết nhãn, thứ tự focus/đọc, trạng thái thông báo và hành vi bàn phím cho component; kiểm trên thiết bị thật. | Ngay |
| `/figma-use`: đọc canvas, layer, variables, component | Nếu có Figma kết nối, đọc frame và metadata thật rồi mới thiết kế/sửa; ghi provenance của token và component. | Khi có Figma |
| `/figma-generate-design`: tạo từ component đã duyệt | Dựng màn từ component library hiện hữu, không tạo nút/input mới trùng chức năng; design review trước code. | Sau khi có library |
| `/audit-design-system`: tìm chỗ lệch chuẩn | Báo cáo token ngoài chuẩn, component bị tách, trạng thái thiếu, typography và spacing lệch; phân loại theo ảnh hưởng. | Sau khi có library |
| `/apply-design-system`: đưa phần tử lệch về chuẩn | Sửa từng nhóm có preview/diff và rollback; không áp dụng hàng loạt khi làm hỏng layout hoặc accessibility. | Sau audit và review |
| `/sync-figma-token`: so sánh Figma với code | So tên/giá trị/token version, báo thiếu/khác, chọn nguồn chân lý trước khi đồng bộ. | Khi có Figma + code |
| `/figma-generate-library`: code → Figma | Hữu ích nếu UI đã phát triển nhanh hơn thư viện Figma; mapping component Flutter ↔ variant cần người duyệt. | Sau khi code ổn định |
| `/cc-figma-component` và `/cc-figma-tokens`: JSON chung | Có thể dùng design contract có version để tạo token/component ở hai bên; schema và generator phải được kiểm chứng. | Khi có nhu cầu đồng bộ lặp lại |

### 11.1 Lộ trình phù hợp với hiện trạng JaLish

**Bây giờ, không có Figma:** làm brief, flow, wireframe, token nhỏ và component Flutter cho onboarding/search/review. Lưu quyết định trong repo, chụp screenshot chạy thật, rà bằng checklist ở §8. Không tạo file JSON “chuẩn chung” giả khi chưa có design system đã duyệt.

**Khi bắt đầu dùng Figma:** xác định ai sở hữu file, tên frame, component/variant, variables, mode sáng/tối, cách gắn version với commit và quyền đọc/ghi của Codex. Dùng công cụ Figma phù hợp nếu được kết nối; nếu chưa kết nối, dùng ảnh/export và ghi rõ giới hạn, không tuyên bố đã đọc layer/variable.

**Khi có cả Figma và Flutter:** chọn một nguồn chân lý cho từng token; lập bảng mapping `token name → Figma variable → Flutter Theme/extension → màn sử dụng`. Mỗi thay đổi token tạo diff có thể review, screenshot trước/sau, accessibility check và kế hoạch rollback. Báo cáo drift trước, chỉ sửa sau khi chủ thiết kế/tech lead chốt.

**Khi app lớn lên:** cân nhắc đồng bộ tự động hoặc JSON design contract nếu việc đối chiếu thủ công lặp lại nhiều lần. Generator phải kiểm tra schema, kiểu dữ liệu, biến thể, tên token, xung đột và output; không coi JSON hợp lệ là giao diện đúng.

### 11.2 Mẫu brief và design contract

```text
Màn hình/flow:
Người dùng và việc họ muốn hoàn thành:
Một hành động chính:
Tông giọng và điểm nhận diện:
Nội dung EN/JA và ví dụ dài nhất cần chứa:
Ràng buộc nghiệp vụ/API:
Component/token hiện có:
Trạng thái loading/empty/error/offline:
Accessibility: nhãn, thứ tự đọc, focus, 200% text:
Thiết bị và kích thước cần kiểm:
Tiêu chí pass/fail và ảnh cần chụp:
```

Một design contract có thể gồm `version`, `tokens.color`, `tokens.type`, `tokens.space`, `tokens.radius`, `components.<name>.variants/states` và `mappings.figma/flutter`. **Không copy các giá trị màu/kích thước minh họa trong bài viết** vào JaLish; chúng là ví dụ của một sản phẩm khác.

### 11.3 Prompt khi có file Figma thật

```text
Đọc docs/uiux/ai-uiux-guide.md, workstream <ID> và Figma file/frame <URL>.
Chỉ dùng công cụ Figma đã được kết nối để kiểm component, variant và variable.
Trả bảng provenance: phần tử → Figma node/variable → token/component Flutter.
Báo phần không truy cập được; không tự đoán. Đề xuất màn <tên> dựa trên
component đã duyệt, kèm state inventory và accessibility spec.
Trước khi sửa Figma hoặc code hàng loạt, đưa diff/preview để người phụ trách
chốt. Sau thay đổi, so sánh screenshot, token và semantics thực tế.
```

### 11.4 Giới hạn cần nhớ

- Bài viết dùng tên Claude và các lệnh `/...`; trong JaLish đó **không phải lệnh Codex đã cài**. Chuyển ý tưởng thành task/guide/test, chỉ tạo skill khi có workflow lặp lại và công cụ thật.
- “Tự động tạo accessibility spec” chỉ là bản nháp. Screen reader output, thứ tự focus và hành vi thật phải được kiểm bằng TalkBack/VoiceOver và CMS keyboard.
- “Rà toàn bộ design system” có thể tạo báo cáo sai nếu canvas, code hoặc token chưa được đọc đủ. Luôn ghi phạm vi đã quét và thứ chưa thể quét.
- Đồng bộ token hai chiều có thể ghi đè quyết định mới. Luôn chỉ rõ nguồn chân lý, version, conflict policy và người duyệt.
- Trong JaLish, đúng ngữ nghĩa học liệu, trạng thái lưu dữ liệu và accessibility được ưu tiên khi một mẫu Figma chỉ đẹp ở ảnh tĩnh.

## Nguồn chính thức

- [Flutter Accessibility](https://docs.flutter.dev/ui/accessibility)
- [Flutter UI design & styling](https://docs.flutter.dev/ui/accessibility/ui-design-and-styling)
- [Flutter accessibility testing](https://docs.flutter.dev/ui/accessibility/accessibility-testing)
- [Flutter Web accessibility](https://docs.flutter.dev/ui/accessibility/web-accessibility)
- [W3C WCAG 2.2](https://www.w3.org/TR/WCAG22/)
- [Apple Human Interface Guidelines — Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)
