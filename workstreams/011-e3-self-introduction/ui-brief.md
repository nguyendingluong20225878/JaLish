# UI brief — E3 Self-introduction

Người học đã lưu profile English → Japanese cần nhận ra unit Self-introduction, đọc một ví dụ trong ngữ cảnh, làm một câu MCQ và hiểu kết quả/review. Prototype bấm được ở `/e3-prototype.html` khi chạy Vite dev; dữ liệu tự soạn chưa duyệt, không gọi backend hay lưu tiến độ. Không dùng nhãn pilot.

Phân cấp: Account → unit objective → activity → ACK/result → review. Mỗi màn một hành động chính. State lab chỉ để review loading, empty, offline, stale; trong unconfirmed khóa nó để không đánh mất attempt ID. Màn review là đọc lại câu, chưa phải lịch FSRS. Ví dụ Unit dùng tên khác câu hỏi để không hé đáp án nguyên văn.

Token dùng lại từ `theme-paper.css`: nền `--bg`, card `--surface`, chữ `--ink`, line `--line`, CTA `--accent`, focus `--focus`, warning `--warning-soft`. Component: header, state lab, unit card, fieldset/radio option, status/alert, result và review. Nút ≥48px; tiếng Nhật 22px; radio 20px. Nội dung học và giải thích chỉ EN/JA.

Tiêu chí UI review: ảnh account/unit/activity/result/unconfirmed và state lỗi ở 320/768/1280 CSS px, không tràn ngang; 200% zoom/text trên browser hỗ trợ; Tab/Enter/Space, focus rõ, fieldset/legend và thông báo đọc được bằng screen reader thật. Prototype không chứng minh Auth, backend ACK, provenance nội dung hay học lực. Cần 3–5 người đúng đối tượng thử flow theo product spec trước khi chốt UX.
