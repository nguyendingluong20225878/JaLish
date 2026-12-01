# Một lượt kiểm UI cho chủ dự án

Mở `http://127.0.0.1:5173/` trên máy chạy Docker. Đây là prototype local, không phải học liệu N5 đã duyệt. Kiểm trên một phiên mới sau khi refresh để thấy theme giấy ấm hiện tại.

## Luồng chính

1. Ở màn setup, xác nhận `Japanese through English`, `English → 日本語`, level English riêng và mục tiêu N5 được hiểu đúng. Chọn `Clickable preview` rồi bấm `Start learning`.
2. Đi `Overview → Unit 01 → The lesson → Practice`. Đọc card `学生` và `先生`, ví dụ và kana; thử phát browser speech rồi mở transcript. Không có bản dịch tiếng Việt trong học liệu.
3. Chọn câu trả lời, nộp và xem feedback. Trước nộp không có giải thích/đáp án đúng; sau nộp có nhãn `Preview · not saved`.
4. Vào review, xác nhận front có nhãn chiều EN → JA, chưa hiện answer/rating. Bấm `Reveal answer`, rate một card, đổi sang `日本語 → English`. Rating chỉ hiện sau reveal.
5. Mở `Preview other interface states` và lần lượt xem `loading`, `empty`, `offline`, `error`, `stale`. `Back to unit` trong empty phải về unit; trạng thái nào cũng không tự nhận đã lưu.
6. Nếu muốn kiểm ghi thật, quay lại setup, chọn `Connected demo` rồi làm lại bài và review. Chỉ thông báo saved sau phản hồi server. Nếu mất mạng khi nộp, retry phải giữ câu trả lời/rating; không đổi chiều hoặc rời màn mà không có lựa chọn rõ.

## Kích thước và accessibility

- Chụp welcome, lesson, practice, review front/revealed, empty/error/offline/stale ở 320, 768 và 1280 CSS px; kiểm thêm zoom 200%. Ghi lại vị trí cắt/chồng của kanji, kana, câu dài và nút.
- Dùng Tab/Shift+Tab/Enter/Space đi qua setup, đáp án, reveal, rating và retry. Focus phải thấy được; không cần chuột. Đọc thử bằng screen reader nếu có sẵn trên thiết bị.
- Đối chiếu màu chữ phụ, disabled, lỗi và nút chính trên nền thật; đo contrast bằng công cụ browser. Số trong `design.md` mới là đo token tĩnh.

Gửi ảnh và ghi chú theo tên màn/kích thước/zoom. Sau khi sửa lỗi nhìn thấy, mới mời 3–5 người học mục tiêu theo kịch bản trong `evals.md`.
