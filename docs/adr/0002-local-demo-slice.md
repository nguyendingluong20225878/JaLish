# ADR 0002 — Lát cắt demo local cho unit N5

- Ngày: 18/11/2026
- Trạng thái: Proposed; chỉ áp dụng cho prototype và kiểm chứng local
- Phạm vi: workstream 001

## Bối cảnh

Auth, CMS duyệt nội dung và FSRS-6 chưa có. Đặc tả yêu cầu kiểm một hành trình có thể bấm rồi kiểm hợp đồng React → Spring Boot → PostgreSQL. Không thể gọi fixture chưa duyệt là học liệu published hoặc demo scheduler là FSRS.

## Quyết định cho lát cắt local

1. UI điều hướng và bài học dùng copy tiếng Anh; học liệu chỉ có tiếng Anh/tiếng Nhật. Copy điều hướng này là đề xuất để thử với người học, chưa quyết định localization toàn sản phẩm.
2. Một unit `Self-introduction` có nội dung do dự án tự soạn, trạng thái `sample`, nhãn `Prototype content`. Không đưa fixture vào catalog published. Không dùng tài liệu/audio bên ngoài. Nút nghe của prototype dùng browser speech synthesis và luôn có transcript; audio này không được tính là asset P1/P2.
3. Backend chỉ chạy với `JALISH_DEMO_ENABLED=true` tại local. `POST /api/v1/demo/sessions` tạo learner UUID và cookie HttpOnly SameSite=Lax. Mọi write yêu cầu header riêng `X-JaLish-Demo: 1`; API không bật CORS. User ID lấy từ session cookie, không từ body. Đây là identity thử nghiệm, không thay cho Auth/JWT, rate limit hay bảo vệ production.
4. Attempt và review lưu PostgreSQL với khóa idempotency, version và transaction. Schedule demo dùng khoảng cách cố định theo rating để kiểm UX và hợp đồng; không dùng điểm này làm mastery hay công bố là FSRS. Hai chiều được lưu độc lập.
5. Prototype có thể bấm dùng state trong trình duyệt, luôn ghi rõ `Preview · not saved`. Connected demo chỉ báo đã lưu sau ACK của Spring API. Không tự fallback từ API lỗi sang lưu giả.

## Hệ quả và gate thay thế

- Trước pilot/public: Auth workstream thay demo session; CMS duyệt bởi người khác tác giả, provenance/audio hợp lệ; E4 thay demo scheduler bằng FSRS-6 golden vectors; khóa demo endpoint trong mọi môi trường không local; quyết định localization được chủ sản phẩm chốt.
- Schema demo chỉ chứa bảng cần cho lát cắt và không phải migration đầy đủ của data dictionary. Khi mở rộng, giữ khóa và event đã ghi hoặc có migration chuyển đổi rõ.
- Không deploy production từ workstream này.
