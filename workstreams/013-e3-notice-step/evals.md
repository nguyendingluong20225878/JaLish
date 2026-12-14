# Evals — 013 Notice

| Gate | Cách kiểm | Trạng thái 14/12/2026 |
|---|---|---|
| Contract trước code | [spec.md](spec.md) và [ADR 0011](../../docs/adr/0011-e3-notice-step.md) Proposed | Có bản đề xuất; chờ chủ dự án |
| Không nội dung mới | So câu trong spec với packet §2 | Đạt: 4 dòng lấy nguyên văn packet §2 |
| Không lộ đáp án | PG test: GET trước attempt không có `correct`/`explanationEn`; Notice không chứa câu option đúng `ミナです。` | Chưa có code |
| Progress không đổi | PG test: GET nhiều lần không tạo hoặc đổi `learning_progress` | Chưa có code |
| `lang="ja"` | Component test dòng Notice và ghi chú `さん` | Chưa có code |
| Provenance và quyền | Review CMS hiện `notice:<id>`; Content owner xác nhận quyền | Chưa có |
| Visual/a11y | Screenshot 320/768/1280, 200% text, screen reader | Chưa có |

Lệnh đã chạy lượt này: kiểm liên kết tương đối, `git diff --check`, credential gate (xem REPORT phiên tự chạy).
