# Design brief — unit Self-introduction

Người dùng: người Việt có nền tảng tiếng Anh A2 trở lên, mới học Nhật. Nhiệm vụ: nhận biết hướng English → 日本語, hiểu unit mẫu N5, làm một câu và ôn hai chiều. Cảm giác: yên tĩnh, rõ chữ Nhật, ít nhiễu; điểm nhận diện là đường học ba bước và card nghĩa theo ngữ cảnh.

## Luồng và phân cấp thông tin

`Setup → Home → Unit → Lesson (word/grammar/reading/listening mock) → Practice → Result → Review`. Mỗi màn có một hành động chính. Home nêu bài tiếp, unit nêu mục tiêu, lesson cho cặp sense, practice mới cho chọn đáp án, result mới cho phản hồi, review yêu cầu reveal trước rating. Side navigation cho quay lại; progress là số practice đã nộp, không phải mastery.

## Token và component đề xuất v0

Chưa có design system/Figma đã duyệt. Token CSS trong `apps/web/src/styles.css` là đề xuất cần xem screenshot và review: `--ink #17322f`, `--cream #f6f4ed`, `--paper #fffefa`, `--green #174d43`, `--orange #da744c`, `--focus #d9612f`, `--line #dbe2d9`. Latin dùng Manrope/DM Sans với fallback; tiếng Nhật dùng Noto Sans JP với fallback. Button cao tối thiểu 46px, card radius 9–22px, focus outline 3px. Component: `direction-choice`, `hero-card`, `vocab-card`, `question-card/option`, `review-card/rating-grid`, `error/success-message`. Trạng thái disabled, focus, loading và error có CSS/copy riêng; rating có chữ, không chỉ màu.

## Rủi ro cần kiểm bằng người và browser

- Người học có thể hiểu nhầm `English through Japanese` là đảo chiều card đã đủ một khóa học; kiểm cách diễn giải.
- `N5 sample` có thể bị hiểu là mức đã được chứng nhận; hỏi lại sau flow.
- Browser speech synthesis là mock; xem người học có tưởng là audio học liệu đã duyệt không.
- Rà 320/768/1280px, zoom 200%, keyboard, screen reader và screenshot cho chữ Nhật dài, focus, state offline và reveal. Chưa được gọi là pass nếu browser host không truy cập được.

## Vòng UI trước khi mời người học (18/11/2026)

Giữ hướng nhìn v0, ưu tiên rõ trạng thái lưu và đọc được chữ nhỏ. Khi một attempt/review đã gửi nhưng chưa nhận ACK, điều hướng bị khóa để mã idempotency không bị mất. Người học có thể thử lại cùng mã hoặc chủ động rời phiên; lời nhắc nói rõ kết quả cũ vẫn chưa xác nhận. Lỗi tải GET dùng copy khác lỗi ghi. Không đổi contract API hay thuật toán học.

Token chữ bổ sung: `--quiet-ink` cho thông tin phụ, `--accent-ink` cho nhãn nhấn trên nền sáng. Mục tiêu tương phản 4.5:1 cho chữ thường. Focus dùng outline hiện tại; nút 46px và rating 64px vẫn là kích thước tối thiểu đề xuất. Các giá trị chỉ được chốt sau khi xem screenshot 320/768/1280px và zoom 200% trên browser thật.

## Dark Mode theo ảnh tham chiếu của chủ dự án

**Brief:** Một unit N5 đọc lâu và trả lời từng câu. Cảm giác tập trung, yên tĩnh, hơi hiện đại. Ảnh tham chiếu cho nền tím gần đen, viền card tinh và ánh tím/xanh nhẹ; không dùng mật độ filter, bảng và chữ 10px của dashboard tài chính vì chúng làm bài học khó đọc trên điện thoại. Các hành động reveal, submit, retry và rating giữ vùng chạm lớn. Không đổi học liệu hay API.

**State inventory:** Áp dụng cùng palette cho welcome, home, unit, lesson, practice, result, review front/revealed, loading, empty, offline, error, sending, unconfirmed, stale. Mỗi state giữ nhãn chữ rõ; màu chỉ là tín hiệu bổ sung. Answer không xuất hiện trước submit/reveal; thông báo saved chỉ xuất hiện sau ACK.

**Design tokens v1 đề xuất:** `--bg #090713`, `--surface #151025`, `--surface-raised #1d1732`, `--ink #f4f0ff`, `--muted #c6bed9`, `--accent #b991ff`, `--primary #a87dff`, `--focus #ffd166`, `--line #493862`, `--success #8be0b9`, `--warning #ffbd8f`, `--danger #ffadab`. Latin Manrope/DM Sans, Nhật Noto Sans JP; chữ body ít nhất 14px, nhãn phụ ít nhất 12px, chữ Nhật bài học 20px trở lên. Card 16–22px radius, button tối thiểu 46px, rating tối thiểu 64px. Gradient chỉ dùng cho nền/card hero, không dùng cho chữ nhỏ hoặc tín hiệu trạng thái. Các cặp token chính đo tĩnh theo WCAG: body/bg 17.84:1, muted/surface 10.39:1, accent/surface 7.55:1, primary button text/background 6.64:1.

**Component:** topbar, step trail, setup card, route sidebar, hero, vocab card, lesson block, question option, result feedback, review reveal/rating, status banner và state panel. Các state focus, disabled, loading và error dùng cùng token. Browser host đã kết nối lại ngày 19/11/2026; screenshot và lỗi trực tiếp ở 320/768/1280px và trạng thái zoom 200% do người dùng đặt ghi trong [UI review](ui-review-2026-11-19.md). Screen reader, contrast render và xác nhận số zoom độc lập còn thiếu trước khi coi v1 là chốt.

State lab của preview có `loading`, `offline`, `empty`, `error`, `stale` để chụp cùng một flow. Các màn này ghi rõ là preview; nút của empty thật sự về unit. Không giả lập việc lưu hay retry server trong preview. Service worker cache v3 lưu lại HTML shell mới sau navigation thành công để bản offline không giữ mã UI cũ.

## Hướng giao diện mới theo yêu cầu 19/11/2026

**Brief:** Người Việt biết tiếng Anh A2+ học một unit Nhật N5 mẫu; mỗi màn giúp đọc nghĩa trong ngữ cảnh, trả lời rồi ôn hai chiều. Cảm giác điềm tĩnh, chính xác, ấm và đọc lâu được. Giữ thứ tự, học liệu, API và nghĩa của trạng thái lưu. Điểm nhận diện là chữ Nhật thực trong hero/card và nét son đỏ trầm đánh dấu hành động hay vị trí hiện tại. Yêu cầu mới này thay thế palette tím Dark Mode ở phần lịch sử phía trên.

**State inventory:** welcome/setup; home; unit; lesson gồm vocabulary, pattern, reading, listening mock và transcript; practice chưa chọn/đã chọn/đang gửi/không xác nhận; result đúng/sai; review hai chiều front/revealed/sending/confirmed/empty/stale; preview loading/offline/empty/error/stale. Mỗi state giữ văn bản nói rõ điều gì đã được lưu. Đáp án chỉ hiện sau submit/reveal.

**Tokens và component:** `--bg #f5f2ea`, `--surface #fffefa`, `--surface-raised #f0ece3`, `--ink #26251f`, `--muted #55554d`, `--quiet-ink #66645b`, `--line #d9d4c9`, `--accent #9d3f2f`, `--focus #235d67`, `--success #286247`, `--warning #80501b`, `--danger #9b382e`. DM Sans cho Latin và Noto Sans JP cho tiếng Nhật; chữ 400/500 và 600 khi cần đánh dấu active. Card 10–16px radius; button tối thiểu 48px, rating 72px. `theme-paper.css` áp dụng nhất quán cho topbar, sidebar, direction choice, hero, lesson, option, feedback, review và state panel. Không có gradient hay glow trang trí. Đo contrast tĩnh trên cặp màu chính và xem render ở các breakpoint trước khi chốt.

**Đánh giá cần hoàn tất:** screenshot từng màn/state ở desktop và mobile, kiểm không tràn ngang, Tab/Enter/Space/focus, contrast đã render và trạng thái zoom 200%. Screen reader trên thiết bị thật và usability test 3–5 người vẫn là gate riêng, chỉ ghi đã qua khi thực hiện.
