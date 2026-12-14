# Workstream 013 — Bước Notice trước MCQ Self-introduction

## Intent

Packet N5 ([§2](../011-e3-self-introduction/self-introduction-n5-r1-packet.md#2-điều-kiện-học-trước-và-bước-notice)) ghi rằng MCQ dùng `さん`, `か` và `こちら` trước khi learner được dạy các dấu hiệu này. Chủ dự án đã chọn hướng cho việc này: thêm một bước đọc ngắn "Notice" với tên Ken, đặt trước practice. Cho tới khi có Notice hoặc một unit học trước tương đương, MCQ không được coi là bài học độc lập cho learner thật.

Workstream này chốt **contract và brief** cho Notice trước khi code, theo AGENTS.md ("prototype một hành trình P1 và chốt contract trước khi code hoạt động học"). Lượt đầu (14/12/2026, phiên tự chạy, ticket 06) chỉ có tài liệu và [ADR 0011](../../docs/adr/0011-e3-notice-step.md) ở trạng thái Proposed.

## Acceptance criteria (cho cả workstream)

- Learner `en → ja` thấy Notice trước câu hỏi practice của unit Self-introduction, và mở lại được sau khi đã trả lời.
- Notice chỉ hiển thị câu chữ đã có trong packet §2: ba câu mẫu với Ken, các nhãn vai tiếng Anh và dòng "You don't add さん to your own name." Workstream không soạn nội dung mới.
- Mọi đoạn tiếng Nhật có `lang="ja"`. Không có tiếng Việt trong luồng học.
- Notice không lộ đáp án hay giải thích của MCQ.
- Đọc Notice không ghi progress và không đổi `progress.version`. Ngữ nghĩa 2A/3A của ADR 0006 giữ nguyên.
- Mỗi dòng Notice có provenance riêng và phải được xác nhận quyền, qua AI review (ADR 0008) và Publisher theo cùng quy trình như các thành phần unit khác, trước khi vào CMS.
- API, schema, OpenAPI, client DTO, test PostgreSQL và đặc tả thay đổi trong cùng một PR.

## Ngoài phạm vi

- Unit học trước riêng.
- Audio.
- Bài tập vận dụng (production).
- Mastery hoặc hoàn thành unit.
- Đánh dấu "đã đọc" phía server.
