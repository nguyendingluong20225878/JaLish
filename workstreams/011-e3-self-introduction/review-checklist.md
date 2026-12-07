# Checklist reviewer — E3 Self-introduction

Áp dụng [ADR 0006](../../docs/adr/0006-e3-learning-boundary.md) đã chốt 1A/2A/3A. **Chưa có reviewer ký duyệt**. Ghi người review, ngày, revision/SHA, bằng chứng và giới hạn vào `evals.md`/PR khi thực hiện; không điền tên thay người khác.

## Content owner / Publisher — trước merge hoặc mời learner học thử

- [ ] Chủ dự án kiêm Content owner ghi phạm vi một unit/một MCQ; Publisher có năng lực duyệt EN/JA và khác tác giả revision xác nhận độc lập.
- [ ] Kiểm đúng nghĩa theo sense và pair revision; mục tiêu unit, prompt, đáp án, từng distractor và giải thích EN/JA không sai lệch hoặc lộ đáp án trước submit.
- [ ] Với từng thành phần/asset: lưu tác giả, nguồn, license/quyền sử dụng, attribution và bằng chứng nội dung tự soạn hoặc quyền dùng nguồn ngoài. Nguồn ngoài được duyệt **từng asset**.
- [ ] Thiếu người duyệt, nguồn hoặc bằng chứng quyền: giữ draft; không đưa fixture prototype/demo vào catalog published.

## Auth / kiến trúc — reviewer độc lập trước merge hoặc học thử

- [ ] Xác nhận learner ID lấy từ Auth principal, không nhận `userId` từ client; user khác không đọc/replay attempt.
- [ ] Xác nhận cùng `attemptId`/payload replay response cũ cho đúng learner, payload khác 409; replay đã commit được xét trước 410/revision/version mới.
- [ ] Xác nhận attempt mới trên revision thu hồi trả 410 và không ghi; `baseVersion` kiểm dưới lock, mỗi commit tăng progress.version đúng một lần; practice không đồng nghĩa hoàn thành/mastery.
- [ ] Trên PostgreSQL thật: hai attempt cạnh tranh cùng version, retry mất ACK, rollback giữa attempt/answer/progress, ownership A/B và 410; ghi lệnh, exit, kết quả, SHA. PR Content CMS trước đó kiểm quyền Editor/Publisher, publish guard, draft isolation và rollback của riêng nó.

## Dữ liệu cá nhân — trước khi learner thật ghi attempt

- [ ] [ADR 0007](../../docs/adr/0007-learning-history-retention.md) chuyển từ Proposed sang Accepted, có người chịu trách nhiệm, thị trường/luật áp dụng, thời hạn giữ và cách xóa hoặc ẩn danh learning history. Đường export/xóa có test PostgreSQL.
- [ ] Reviewer xác nhận quyết định đã chốt cho POST attempt: `userId` và trường lạ khác trả `400 INVALID_ATTEMPT` trước khi ghi hoặc replay. Kiểm schema và test PostgreSQL theo mục “Trường lạ” trong `spec.md`.

Quyết định và code của chủ dự án không thay thế hai review độc lập. Được code với fixture test/PostgreSQL trong PR draft; T002/T003 còn mở cho tới khi có bằng chứng tương ứng.
