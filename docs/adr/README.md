# Architecture Decision Records

Tạo `ADR-NNNN-ten-quyet-dinh.md` khi lựa chọn ảnh hưởng kiến trúc, dữ liệu, contract, bảo mật, chi phí hoặc vận hành. Mỗi ADR ghi: trạng thái, bối cảnh, lựa chọn, lý do, lựa chọn khác đã xem, tác động migration/rollback, người chịu trách nhiệm, ngày quyết định.

Các ADR còn phải xác nhận theo §13 của [đặc tả](../spec/system-spec.md): sizing và chi phí production, nguồn/giấy phép 500 cặp + audio, retention/xóa dữ liệu theo thị trường phát hành, capacity sau load test. Không đánh dấu đã chốt trước khi có bằng chứng.

Đang đề xuất: [ADR 0007 — learning history retention/xóa](0007-learning-history-retention.md) (Proposed, chặn học thử E3).

Đang đề xuất: [ADR 0010 — lemma mẫu `[name]` và dùng lại sense trùng nghĩa](0010-lemma-template-and-sense-reuse.md) (Proposed 14/12/2026; khuyến nghị chọn lại sense có sẵn bằng ID; cần quyết trước pair thứ hai cùng mẫu).

Đang đề xuất: [ADR 0011 — bước Notice trước practice E3](0011-e3-notice-step.md) (Proposed 14/12/2026; khuyến nghị Notice là nội dung của unit revision, không lưu progress).

Đã chốt: [ADR 0008 — AI review độc lập thay Publisher ở giai đoạn nội bộ](0008-ai-content-review-internal-stage.md) (Accepted 07/12/2026; Publisher người thật vẫn bắt buộc trước learner thật).

Đã chốt: [ADR 0009 — AI review kỹ thuật độc lập cho T003 ở giai đoạn nội bộ](0009-ai-technical-review-internal-stage.md) (Accepted 08/12/2026; reviewer kỹ thuật người thật vẫn bắt buộc trước production/learner thật).
