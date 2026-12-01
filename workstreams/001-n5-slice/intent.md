# Workstream 001 — N5 Self-introduction prototype và local slice

## Intent

Người Việt biết tiếng Anh cơ bản cần hiểu hướng Japanese through English, mục tiêu của một unit N5, làm một câu luyện có phản hồi và ôn một cặp nghĩa theo hai chiều mà không qua bản dịch tiếng Việt. Nhóm cần kiểm flow với 3–5 người học đúng đối tượng, rồi kiểm hợp đồng dữ liệu trên một lát cắt chạy local.

## Acceptance criteria

- Prototype có thể bấm qua onboarding → home → unit → lesson → submit → result → review; có loading, empty, error/offline, retry, transcript và trạng thái đúng/sai.
- Giao diện learner dùng bảng màu giấy ấm, mực than và son đỏ trầm theo yêu cầu rà soát UI ngày 19/11/2026; nội dung EN/JA và CTA dễ đọc ở 320/768/1280px và text scale 200%. Không dùng gradient/glow trang trí, không đổi hành vi học hoặc trạng thái lưu.
- UI phân biệt rõ preview chưa lưu và connected demo được API xác nhận. Không lộ đáp án trước submit hoặc trước reveal của review.
- Connected demo đi React → Spring Boot → PostgreSQL cho profile, unit, attempt, hai lịch ôn và review event. Learner A không đọc/sửa dữ liệu learner B.
- Attempt/review retry cùng ID và payload không nhân bản; payload khác hoặc baseVersion cũ nhận 409; lỗi giữa event và schedule rollback cả hai.
- Có kịch bản và phiếu ghi quan sát 3–5 người học; kết quả kiểm với người thật chỉ ghi khi thực sự thực hiện.

## Ngoài phạm vi

Auth production, CMS, học liệu đã duyệt, FSRS, audio bản quyền, N5 hoàn chỉnh, deploy.
