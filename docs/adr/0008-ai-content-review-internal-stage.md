# ADR 0008 — AI review độc lập thay Publisher ở giai đoạn nội bộ

- Ngày đề xuất: 07/12/2026
- Trạng thái: **Accepted** ngày 07/12/2026. Người chịu trách nhiệm: chủ dự án `nguyendingluong20225878`, chấp thuận trong phiên làm việc với agent. Bổ sung gate duyệt nội dung của [ADR 0006](0006-e3-learning-boundary.md) cho giai đoạn nội bộ; các phần khác của ADR 0006 giữ nguyên.
- Liên quan: [ADR 0006](0006-e3-learning-boundary.md), [operating model](../adlc/operating-model.md), [packet N5](../../workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md), [prompt AI review](../../workstreams/011-e3-self-introduction/ai-review-prompt.md).

## Bối cảnh

ADR 0006 yêu cầu Publisher có năng lực EN/JA và **khác tác giả** duyệt nghĩa, đáp án, giải thích và provenance trước khi merge hoặc mời learner học thử. Dự án hiện chỉ có một người. Người này là Content owner, đồng thời là tác giả đã ký trong packet N5, nên không tự duyệt được. Chưa có Publisher người thật. Packet N5 đầu tiên (một pair, một MCQ) bị chặn ở gate này.

AI đã hỗ trợ soạn nháp packet. Phiên AI soạn nháp vì vậy thuộc phía tác giả và cũng không duyệt được.

## Quyết định đề xuất

Trong **giai đoạn nội bộ**, gate duyệt nội dung của ADR 0006 được đáp ứng bằng **AI review độc lập cộng chữ ký của Content owner**. Giai đoạn nội bộ là khi chưa có learner thật và chưa publish ở môi trường có learner thật. Điều kiện:

1. **Độc lập với phía soạn.** AI review chạy trong một phiên mới, không có lịch sử soạn nháp. Phiên này chỉ nhận packet tại một SHA/blob cố định và [prompt review](../../workstreams/011-e3-self-introduction/ai-review-prompt.md). Ưu tiên model hoặc nhà cung cấp khác với model đã soạn nháp. Nếu dùng cùng họ model, ghi rõ giới hạn đó.
2. **Ghi đúng tên.** Kết quả luôn gọi là “AI review”, ghi model, ngày, SHA/blob đã đọc và toàn văn kết quả. Không gọi là Publisher. Không ghi tên người duyệt.
3. **Content owner xử lý từng phát hiện.** Mỗi mục “Không đạt” hoặc “Cần người quyết” phải được sửa hoặc có lý do giữ nguyên. Sửa nội dung thì tạo SHA mới, xác nhận lại quyền cho thành phần bị sửa và chạy lại AI review trên SHA mới. Content owner ký kết luận cuối trên PR.
4. **Phạm vi được mở.** Đạt bước trên thì được: merge PR tài liệu nội dung, và nhập nội dung vào **DB thử** để kiểm luồng. Trong DB thử, tài khoản duyệt phải là tài khoản thử, được gắn nhãn rõ và không tính là bằng chứng Publisher. Local publish mặc định vẫn khóa.
5. **Phạm vi không mở.** Không mời learner thật và không publish ở môi trường có learner thật khi chưa có Publisher người thật duyệt. Publisher người thật đó có thể duyệt bổ sung trên bản đã qua AI review. Không dùng tài khoản thứ hai do chính tác giả điều khiển để approve nội dung thật. Không đổi ràng buộc `created_by ≠ reviewed_by` của CMS. Reviewer kỹ thuật (T003), screen reader thực và ADR 0007 không đổi.

## Lựa chọn khác đã cân nhắc

| Lựa chọn | Đánh giá |
|---|---|
| Ghi một Publisher không có thật, hoặc tác giả dùng tài khoản thứ hai để approve | Loại. Tạo bằng chứng duyệt giả và vô hiệu ràng buộc tác giả ≠ người duyệt. |
| Bỏ gate duyệt nội dung | Loại. Nội dung chỉ còn một người kiểm; rủi ro tăng khi mở rộng tới 100–500 pair. |
| Chờ Publisher người thật cho mọi bước | Vẫn bắt buộc trước learner thật, nhưng chặn mọi tiến độ nội bộ. |

## Giới hạn và rủi ro

- AI có thể chia sẻ điểm mù với AI soạn nháp, nhất là độ tự nhiên tiếng Nhật và mức độ khó. Giảm bằng cách dùng model khác, prompt yêu cầu tìm lỗi, và buộc Content owner xử lý từng phát hiện.
- AI có thể đồng ý theo lập luận có sẵn trong packet. Prompt yêu cầu tự đánh giá trước khi đọc phần lý do biên tập.
- AI review không chứng nhận mức N5, không xác nhận quyền và không thay review kỹ thuật.

## Tác động và rollback

Chỉ đổi quy trình; không có migration hay đổi code. Rollback: chuyển ADR này sang Superseded hoặc Rejected; gate ADR 0006 áp dụng lại đầy đủ. Nội dung đã merge vẫn ở trạng thái chưa publish cho learner.

## Kế hoạch

1. Đã xong 07/12/2026: chủ dự án chấp thuận; ADR 0006 có chú thích trỏ tới ADR này.
2. Chạy AI review cho packet N5 trên PR #16 theo [prompt](../../workstreams/011-e3-self-introduction/ai-review-prompt.md), ghi kết quả vào PR và `evals.md`.
3. Khi có Publisher người thật, họ duyệt bổ sung trước khi mời learner thật.
