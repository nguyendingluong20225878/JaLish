# ADR 0009 — AI review kỹ thuật độc lập cho T003 ở giai đoạn nội bộ

- Ngày đề xuất: 07/12/2026
- Trạng thái: **Accepted** ngày 08/12/2026. Người chịu trách nhiệm: chủ dự án `nguyendingluong20225878`, chấp thuận trong phiên làm việc với agent. Áp dụng cho T003 của #14 và #15.
- Liên quan: [ADR 0008](0008-ai-content-review-internal-stage.md) (mô hình tương tự cho nội dung), [ADR 0006](0006-e3-learning-boundary.md), [operating model](../adlc/operating-model.md), [tasks 011 — T003](../../workstreams/011-e3-self-introduction/tasks.md).

## Bối cảnh

T003 yêu cầu reviewer kỹ thuật độc lập xác nhận Auth/ownership, idempotency, `baseVersion`, race, 410 và rollback trên PostgreSQL trước khi merge #14 (POST attempt/progress) và #15 (UI học). Dự án chỉ có một người; code của #14/#15 do agent viết theo yêu cầu của người này. Không có reviewer kỹ thuật người thật, nên #14 → #15 → #16 không merge được dù CI đạt. Đây cùng dạng vướng mắc mà ADR 0008 đã giải quyết cho nội dung.

## Quyết định

Trong **giai đoạn nội bộ** (chưa có learner thật, chưa deploy môi trường có learner thật), T003 được đáp ứng bằng **AI review kỹ thuật độc lập cộng chữ ký của chủ dự án**, với điều kiện:

1. **Độc lập với phía viết code.** Phiên mới, không có lịch sử viết code; chỉ nhận diff của PR tại SHA cố định, đặc tả liên quan và checklist T003. Ưu tiên model/nhà cung cấp khác; nếu cùng họ model thì ghi rõ giới hạn.
2. **Bằng chứng chạy được.** Mỗi mục checklist (Auth/ownership, idempotency, `baseVersion`, race, 410, rollback) phải trỏ tới test PostgreSQL thật đang có trong PR và kết quả CI của đúng SHA, hoặc bị ghi “Không đạt”. Ý kiến không kèm bằng chứng không đóng mục nào.
3. **Ghi đúng tên.** Kết quả gọi là “AI technical review”, ghi model, ngày, SHA, toàn văn kết quả. Không gọi là reviewer người.
4. **Chủ dự án xử lý từng phát hiện.** Mỗi mục “Không đạt”/“Cần người quyết” được sửa (commit mới, CI mới, review lại phần bị sửa) hoặc có lý do giữ. Chủ dự án ký kết luận trên PR.
5. **Phạm vi mở:** merge #14 → #15 → #16 vào nhánh đích và chạy trên môi trường nội bộ/thử. **Phạm vi không mở:** deploy production, mời learner thật, cấp quyền Admin. Trước các bước này vẫn cần reviewer kỹ thuật người thật (có thể duyệt bổ sung trên bản đã qua AI review). Không đổi gate CI, credential gate, ADR 0007 hay yêu cầu screen reader thực.

## Lựa chọn khác đã cân nhắc

| Lựa chọn | Đánh giá |
|---|---|
| Chờ reviewer người thật | An toàn nhất nhưng chặn mọi tiến độ nội bộ không thời hạn. |
| Merge chỉ dựa trên CI | Loại. CI chỉ kiểm điều test đã viết; không ai rà test có đủ hay không. |
| Tác giả tự review | Loại. Không độc lập. |

## Giới hạn và rủi ro

- AI review có thể chia sẻ điểm mù với agent viết code, nhất là race và bảo mật. Giảm bằng điều kiện 2 (mỗi mục cần test PostgreSQL thật) và model khác.
- AI review không thay security review hay pentest; không đủ cho production.

## Tác động và rollback

Chỉ đổi quy trình; không có migration hay đổi code. Rollback: chuyển ADR sang Rejected/Superseded; T003 trở lại yêu cầu reviewer người thật. Code đã merge vẫn ở giai đoạn nội bộ.

## Kế hoạch

1. Soạn prompt review kỹ thuật kèm checklist T003, cố định SHA của #14 và #15.
2. Chạy trong phiên mới, ghi kết quả vào PR và `evals.md`; chủ dự án xử lý và ký.
3. Merge theo thứ tự #14 → #15 → #16 do chủ dự án bấm; mỗi bước chờ CI đạt.
