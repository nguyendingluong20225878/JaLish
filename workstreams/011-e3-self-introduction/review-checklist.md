# Checklist reviewer — E3 Self-introduction

Áp dụng [ADR 0006](../../docs/adr/0006-e3-learning-boundary.md) đã chốt 1A/2A/3A. **Chưa có reviewer ký duyệt**. Ghi người review, ngày, revision/SHA, bằng chứng và giới hạn vào `evals.md`/PR khi thực hiện; không điền tên thay người khác.

## Content owner / Publisher — trước code phụ thuộc và trước publish

- [ ] Lead biên tập JA←EN xác nhận phạm vi một unit/một MCQ, người Publisher có năng lực duyệt EN/JA và khác tác giả revision.
- [ ] Kiểm đúng nghĩa theo sense và pair revision; mục tiêu unit, prompt, đáp án, từng distractor và giải thích EN/JA không sai lệch hoặc lộ đáp án trước submit.
- [ ] Với từng thành phần/asset: lưu tác giả, nguồn, license/quyền sử dụng, attribution và bằng chứng nội dung tự soạn hoặc quyền dùng nguồn ngoài. Nguồn ngoài được duyệt **từng asset**.
- [ ] Thiếu người duyệt, nguồn hoặc bằng chứng quyền: giữ draft; không đưa fixture prototype/demo vào catalog published.

## Auth / kiến trúc — contract trước code, PostgreSQL sau code

- [ ] Trước code: xác nhận learner ID lấy từ Auth principal, không nhận `userId` từ client; user khác không đọc/replay attempt.
- [ ] Trước code: xác nhận cùng `attemptId`/payload replay response cũ cho đúng learner, payload khác 409; replay đã commit được xét trước 410/revision/version mới.
- [ ] Trước code: xác nhận attempt mới trên revision thu hồi trả 410 và không ghi; `baseVersion` kiểm dưới lock, mỗi commit tăng progress.version đúng một lần; practice không đồng nghĩa hoàn thành/mastery.
- [ ] Sau code: chạy PostgreSQL thật cho hai attempt cạnh tranh cùng version, retry mất ACK, rollback khi lỗi giữa attempt/answer/progress, ownership A/B và 410; ghi lệnh, exit, kết quả, SHA.

Quyết định của chủ dự án trong ADR không thay thế các xác nhận và test trên. T002/T003 của `tasks.md` còn mở cho tới khi có bằng chứng tương ứng.
