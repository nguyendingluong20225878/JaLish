# Intent — JaLish

## Vấn đề

Người Việt đã biết cơ bản tiếng Nhật và tiếng Anh thiếu một cách học giúp liên kết trực tiếp hai ngôn ngữ. Học bằng cặp từ đơn thường sai nghĩa hoặc sắc thái; học qua tiếng Việt làm chậm việc hình thành liên kết Nhật ↔ Anh.
Người Việt có nền tảng tiếng Anh muốn học tiếng Nhật, hoặc có nền tảng tiếng Nhật muốn học tiếng Anh, nhưng không muốn học qua bản dịch tiếng Việt. Họ muốn dùng ngôn ngữ đã biết làm cầu nối và ôn lại ngôn ngữ đó trong lúc học ngôn ngữ đích.

## Kết quả mong muốn

Người học theo một lộ trình gồm unit và bài học về từ vựng trong ngữ cảnh, ngữ pháp, đọc, nghe, luyện tập, kiểm tra và ôn tập. Cặp **nghĩa tiếng Anh ↔ nghĩa tiếng Nhật** có ví dụ, cách đọc và lịch ôn riêng cho mỗi chiều. Người biên tập kiểm tra nội dung trước khi xuất bản. Hệ thống đo tiến độ theo chương trình và kỹ năng, lượt ôn đúng hạn và lỗi học liệu. Chi tiết phạm vi/phát hành ở [đặc tả chương trình học](docs/spec/product-learning-spec.md).

## Người dùng

- Learner: người Việt có nền tảng ít nhất một trong hai ngôn ngữ; tự khai báo trình độ từng ngôn ngữ, chọn ngôn ngữ nền và ngôn ngữ đích. Nếu chưa đủ trình độ nền để hiểu bài, hệ thống gợi ý lộ trình dễ hơn.
- Editor/Publisher/Admin: tạo, duyệt, xuất bản và quản trị nội dung.

## Bất biến sản phẩm

- Không dùng tiếng Việt trong thẻ, ví dụ, bài tập, giải thích học thuật và phản hồi AI. Giao diện tài khoản/vận hành có thể dùng tiếng Việt.
- Một cặp học là hai nghĩa cụ thể có ngữ cảnh, không phải hai chuỗi từ bất kỳ.
- Lịch ôn hai chiều độc lập; review phải idempotent và chống ghi đè giữa thiết bị.
- Chỉ nội dung đã được người khác người tạo duyệt mới đến người học.

## Giới hạn MVP

Nền tảng phát hành đầu tiên là web responsive/PWA cho learner và CMS. Stack đã chốt: Java Spring Boot, ReactJS, PostgreSQL và Docker theo [ADR 0001](docs/adr/0001-stack-and-platform.md). Native Android/iOS cần quyết định riêng sau MVP.

Ưu tiên Japanese through English cho pilot và MVP; thẻ/ôn hai chiều có ngay, khóa học English through Japanese hoàn chỉnh triển khai theo chương trình riêng sau pilot. Pilot có ít nhất 3 unit hoàn chỉnh và 100 cặp nghĩa đã duyệt. MVP công khai có 500 cặp nghĩa đã duyệt, bài học từ/ngữ pháp/đọc/nghe, audio và transcript cho bài nghe, kiểm tra unit và ôn tập. Không gọi toàn bộ N5 hoàn chỉnh khi chưa đạt ma trận mục tiêu. N5→N1 và English through Japanese là lộ trình mở rộng. AI, phòng luyện nói, ghi âm, Google login, trả phí và đồng bộ lượt ôn offline thuộc giai đoạn sau. Xem [đặc tả chương trình học](docs/spec/product-learning-spec.md) và [đặc tả kỹ thuật](docs/spec/system-spec.md).

## Kiểm chứng

Tạo bản dùng thử nội bộ với 100 cặp đã duyệt trước khi gọi là MVP công khai. Mọi feature có acceptance criteria quan sát được, test phù hợp và bằng chứng trong PR.

