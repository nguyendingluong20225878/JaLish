# UI brief — E3 Self-introduction

Người học đã lưu profile English → Japanese cần nhận ra unit Self-introduction, đọc một ví dụ trong ngữ cảnh, làm một câu MCQ và hiểu kết quả/review. Prototype bấm được ở `/e3-prototype.html` khi chạy Vite dev; dữ liệu tự soạn chưa duyệt, không gọi backend hay lưu tiến độ. Không dùng nhãn pilot.

Phân cấp: Account giả lập → unit objective → activity → submitting → ACK/result hoặc unconfirmed → review. Mỗi màn một hành động chính. State lab chỉ để review loading, empty, error, offline, stale; trong submitting/unconfirmed khóa nó để không đánh mất attempt ID. Header prototype không dẫn sang Account thật khi đang giữ ID trong bộ nhớ. Mở một lượt mới qua State lab phải tạo attempt ID mới, không giữ đáp án cũ. Màn review là đọc lại câu, chưa phải lịch FSRS. Ví dụ Unit dùng tên khác câu hỏi để không hé đáp án nguyên văn. Mọi state giả lập phải nói rõ không có dữ liệu server.

Token dùng lại từ `theme-paper.css`: nền `--bg`, card `--surface`, chữ `--ink`, line `--line`, CTA `--accent`, focus `--focus`, warning `--warning-soft`. Component: header, state lab, unit card, fieldset/radio option, status/alert, result và review. Nút ≥48px; tiếng Nhật 22px; radio 20px. Nội dung học và giải thích chỉ EN/JA.

Tiêu chí UI review: ảnh account/unit/activity/result/unconfirmed và state lỗi ở 320/768/1280 CSS px, không tràn ngang; 200% zoom/text trên browser hỗ trợ; Tab/Enter/Space, focus rõ, fieldset/legend và thông báo đọc được bằng screen reader thật. Prototype không chứng minh Auth, backend ACK, provenance nội dung hay học lực. Cần 3–5 người đúng đối tượng thử flow theo product spec trước khi chốt UX.

**UI thật `/learn` (PR draft sau POST):** dùng token `theme-paper.css` qua lớp `learn-*` (`--surface`, `--line`, `--accent`, `--accent-soft`, `--focus`, `--warning-soft`, `--success`/`--danger` soft), không thêm giá trị màu mới. Option radio cao ≥48px, chữ Nhật 22px, focus outline 3px `--focus`. Đúng/sai thể hiện bằng chữ và ký hiệu, không chỉ bằng màu. Trang dev-only `learn-fixture.html` có banner "UI fixture — mocked responses" để chụp ảnh và kiểm bàn phím; không nằm trong build production.
