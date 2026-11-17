# Quy trình ADLC cho JaLish

## Chuỗi artifact

`intent.md → spec.md → plan.md → tasks.md → evals.md → code + tests → PR/review → release/telemetry → intent mới`.

- **Intent:** vấn đề, người dùng, kết quả, bất biến, điều chưa biết; chủ sản phẩm duyệt phạm vi.
- **Spec:** contract hành vi, dữ liệu/API, lỗi và acceptance criteria; người phụ trách nghiệp vụ/kiến trúc duyệt.
- **Plan:** thứ tự kỹ thuật, migration, phụ thuộc, rủi ro, rollback; tech lead duyệt quyết định rủi ro.
- **Tasks:** việc nhỏ có đường dẫn đích, điều kiện xong, phụ thuộc; không viết task “làm toàn bộ module”.
- **Evals:** kiểm chứng tự động và thủ công cho rủi ro thật; ghi bằng chứng và link CI vào PR.
- **Build/review:** agent có thể tạo diff, người phụ trách review ngữ nghĩa học liệu, dữ liệu, auth và deploy.
- **Maintain:** tín hiệu từ production tạo issue/intent mới, có mức ưu tiên và điều kiện tái hiện.

## Vòng lặp một thay đổi

1. Chọn một lát cắt dọc, mở `workstreams/NNN-slug`. Sao chép cấu trúc của workstream 000.
2. Viết intent và spec với ví dụ, lỗi, trạng thái dữ liệu, acceptance criteria. Nếu khác baseline, cập nhật baseline hoặc ghi ADR.
3. Viết plan, tasks và evals. Tách task theo thay đổi có thể review; đánh dấu phụ thuộc.
4. Agent làm từng task trên branch. Chạy formatter, build, unit/integration/contract tests và các eval của lát cắt.
5. PR phải nêu intent, file contract thay đổi, migration/rollback, test đã chạy và giới hạn. Người review kiểm tra diff cùng bằng chứng.
6. Merge khi CI và review đạt; deploy staging, kiểm tra smoke test và telemetry. Production cần người chịu trách nhiệm xác nhận. Ghi release/incident vào `ops/`.
7. Nếu telemetry hoặc phản hồi người học lộ lỗi nghĩa, tạo intent mới. Không sửa trực tiếp revision đã xuất bản khi thay đổi ngữ nghĩa.

## Gate theo rủi ro

| Loại thay đổi | Gate tối thiểu |
|---|---|
| UI thuần, không đổi contract | Build + kiểm tra màn hình/trạng thái liên quan + review |
| API/schema | Migration trên DB thật + contract/client test + rollback plan + review |
| Review/FSRS hoặc offline | Golden vectors + idempotency/race/rollback tests + review kỹ thuật |
| Nội dung học | Kiểm tra ngữ nghĩa Anh/Nhật, nguồn/giấy phép, người duyệt khác người tạo |
| Auth/role/dữ liệu cá nhân | Ownership/abuse tests + review bảo mật + secret scan |
| Production | CI xanh + staging smoke + backup/restore gate theo phát hành + xác nhận người phụ trách |

## Quy tắc bằng chứng

- Không coi “agent đã chạy test” là bằng chứng nếu không có lệnh, exit code và kết quả kiểm chứng được.
- Evals phải phát hiện lỗi có ý nghĩa: nhầm sense, lộ đáp án, duplicate review, stale version, sai quyền hoặc sai migration.
- Tài liệu, code và test cùng phiên bản commit. Issue/PR và commit là audit trail; không cần tạo nghi thức ký duyệt cho mọi sửa nhỏ.
- Trạng thái `TODO`, `In progress`, `Done`, `Blocked` nằm trong `tasks.md`; chỉ `Done` sau khi đạt eval và được review.

