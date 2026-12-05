# E3 — Self-introduction, lát cắt học tập đầu tiên

## Intent

Learner đã xác minh và lưu profile `en → ja` cần đi từ Account đến một unit Self-introduction, làm một câu chọn đáp án theo sense/revision đã duyệt, nhận kết quả sau submit và biết trạng thái ôn. Prototype kiểm hành trình trước; bản thật chỉ đọc nội dung published và gắn attempt với user từ Auth. Không dùng `demo_*` hay session demo làm dữ liệu học chính thức.

## Acceptance criteria của PR chuẩn bị này

- Có prototype bấm được, độc lập API, ghi rõ học liệu minh họa chưa duyệt và không lưu; đi Account → unit → activity → submitting → result → review; có loading, empty, error, offline, stale, submit chưa xác nhận.
- Có state inventory, brief, contract đề xuất, ranh giới hệ thống, kế hoạch migration/OpenAPI/client/PostgreSQL và câu hỏi ADR trước code phụ thuộc.
- Có ảnh/AX ở kích thước liên quan và giới hạn kiểm chứng ghi thật. Không gọi sản phẩm là pilot.
- Quyết định 1A/2A/3A của chủ dự án được ghi trong ADR 0006 và contract; quyền học liệu, Publisher khác tác giả và Auth/kiến trúc review phải có bằng chứng riêng trước merge hoặc mời learner học thử.
- Gate mới: cho phép code API/schema trong PR draft với fixture test và PostgreSQL thật; trước merge hoặc mời learner học thử phải có Publisher khác tác giả và reviewer kỹ thuật độc lập. Chủ dự án là Content owner kiêm người triển khai; không tự tính hai review này đã đạt.

## Ngoài phạm vi

Endpoint/migration E3, xuất bản unit/học liệu, toàn N5, audio/FSRS, deploy và merge.
