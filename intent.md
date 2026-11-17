# Intent — JaLish

## Vấn đề

Người Việt đã biết cơ bản tiếng Nhật và tiếng Anh thiếu một cách học giúp liên kết trực tiếp hai ngôn ngữ. Học bằng cặp từ đơn thường sai nghĩa hoặc sắc thái; học qua tiếng Việt làm chậm việc hình thành liên kết Nhật ↔ Anh.

## Kết quả mong muốn

Người học nhận được cặp **nghĩa tiếng Anh ↔ nghĩa tiếng Nhật trong ngữ cảnh**, có ví dụ, reading và lịch ôn riêng cho mỗi chiều. Người biên tập kiểm tra nội dung trước khi xuất bản. Hệ thống đo được hoàn thành bài, lượt ôn đúng hạn và lỗi học liệu.

## Người dùng

- Learner: người Việt tự khai báo tiếng Anh từ A2 và tiếng Nhật từ N5.
- Editor/Publisher/Admin: tạo, duyệt, xuất bản và quản trị nội dung.

## Bất biến sản phẩm

- Không dùng tiếng Việt trong thẻ, ví dụ, bài tập, giải thích học thuật và phản hồi AI. Giao diện tài khoản/vận hành có thể dùng tiếng Việt.
- Một cặp học là hai nghĩa cụ thể có ngữ cảnh, không phải hai chuỗi từ bất kỳ.
- Lịch ôn hai chiều độc lập; review phải idempotent và chống ghi đè giữa thiết bị.
- Chỉ nội dung đã được người khác người tạo duyệt mới đến người học.

## Giới hạn MVP

Android/iOS cho Learner; Flutter Web cho CMS; 500 cặp nghĩa được duyệt để phát hành công khai. Google login, AI, trả phí và đồng bộ lượt ôn offline thuộc giai đoạn sau. Xem phạm vi, điều kiện phát hành và các quyết định kỹ thuật ở [system-spec.md](docs/spec/system-spec.md).

## Kiểm chứng

Tạo bản dùng thử nội bộ với 100 cặp đã duyệt trước khi gọi là MVP công khai. Mọi feature có acceptance criteria quan sát được, test phù hợp và bằng chứng trong PR.

