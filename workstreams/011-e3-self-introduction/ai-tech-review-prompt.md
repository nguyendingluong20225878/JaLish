# Prompt AI review kỹ thuật độc lập — T003 (#14, #15)

Dùng theo [ADR 0009](../../docs/adr/0009-ai-technical-review-internal-stage.md) (**Accepted** 08/12/2026). Kết quả là “AI technical review”, không phải reviewer người. Chỉ mở merge #14 → #15 → #16 ở giai đoạn nội bộ.

## Cách chạy

1. Phiên mới, không có lịch sử viết code. Ưu tiên model/nhà cung cấp khác với model đã viết code (Claude Opus 5.5).
2. Đầu vào cố định:
   - #14 POST attempt/progress: `git diff 8a83279ea31d0ef11e67481ae5e9e6533712cef9 ce474de0aef957b19e0d7bc13a784b0991b3405f`.
   - #15 UI học: `git diff ce474de0aef957b19e0d7bc13a784b0991b3405f 31dd7032cd56ce57f33062c1830f8279b5b8e91a`.
   - Được đọc file đầy đủ tại các SHA trên bằng `git show <sha>:<path>` (chỉ đọc).
3. Dán prompt bên dưới, không sửa. Ghi model, ngày, SHA và toàn văn kết quả vào PR/`evals.md`; chủ dự án xử lý từng mục và ký.

## Prompt

```text
Bạn là reviewer kỹ thuật độc lập cho một modular monolith Java Spring Boot + PostgreSQL + React.
Bạn KHÔNG phải tác giả. Mục tiêu là TÌM LỖI có thể tái hiện, không khen. Không chắc thì ghi "Cần người quyết" và lý do.

Phạm vi: diff của PR #14 (POST attempt/progress cho một MCQ) và PR #15 (UI học gọi GET unit và POST attempt).
Ranh giới kiến trúc: API → Application → Domain; Infrastructure → Application/Domain; Domain không phụ thuộc framework.

Với mỗi mục T1–T8, kết luận Đạt chỉ khi bạn chỉ ra được (a) code thực hiện bảo đảm đó và (b) test chạy trên
PostgreSQL thật (không mock DB) kiểm đúng bảo đảm đó, kèm tên file và tên test. Thiếu (b) thì là Không đạt.

T1. Auth/ownership: learner chỉ đọc/ghi attempt và progress của chính mình; userId không nhận từ body (phải 400).
T2. Idempotency: gửi lại cùng attemptId + cùng payload trả cùng kết quả, không tạo bản ghi mới;
    cùng attemptId nhưng payload khác bị từ chối.
T3. baseVersion: progress dùng optimistic concurrency; baseVersion cũ trả conflict, không ghi một phần.
T4. Race: hai request đồng thời (cùng attemptId, hoặc cùng baseVersion) cho kết quả nhất quán, không trùng, không mất cập nhật.
T5. 410/revision: revision bị thay thế hoặc unit/activity không còn published được xử lý đúng mã lỗi và không ghi.
T6. Rollback: lỗi giữa transaction (ví dụ commit thất bại) không để lại attempt/answer/progress dở dang.
T7. Không lộ đáp án: trước ACK, GET và UI không trả/không hiển thị đáp án đúng, isCorrect, explanation hay provenance nội bộ.
T8. UI: retry sau mất ACK dùng lại đúng attemptId và payload; bản ghi chờ không chứa token/email;
    lỗi 401/403/404/409/410/503 có trạng thái riêng; tiếng Nhật có lang="ja".

Thêm:
X1. Lỗi bảo mật khác (injection, CSRF, log lộ dữ liệu cá nhân hoặc token).
X2. Vi phạm ranh giới kiến trúc.
X3. Migration: có rollback/không phá dữ liệu; ràng buộc DB khớp với bảo đảm ở T1–T6.

ĐỊNH DẠNG TRẢ LỜI (tiếng Việt, giữ tiêu đề):
Model và phiên bản:
SHA đã đọc:
Với từng mục T1–T8, X1–X3, một dòng:
  <mã> — Đạt | Không đạt | Cần người quyết — code: <file:dòng> — test: <file#tên test> — ghi chú/đề xuất
Tóm tắt:
  PR #14: Đạt | Cần sửa | Từ chối
  PR #15: Đạt | Cần sửa | Từ chối
  Các thay đổi bắt buộc trước khi merge (liệt kê, hoặc "Không có"):
  Giới hạn của bản review này:
```

## Chủ dự án ký sau AI technical review

```text
AI technical review: <file kết quả>
Đã xử lý từng mục Không đạt/Cần người quyết: <mã — sửa/giữ — lý do>
SHA sau xử lý: #14 <sha>, #15 <sha>; CI: <run>
Chủ dự án: nguyendingluong20225878 — ngày:
Ghi chú: AI technical review không thay reviewer kỹ thuật người thật trước production hoặc learner thật.
```
