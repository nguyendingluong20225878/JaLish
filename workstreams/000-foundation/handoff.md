# Handoff — Foundation

Ngày 04/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và các ADR liên quan trước khi tiếp tục E0.

Các lát cắt 001–007 đã tạo demo Spring/React/PostgreSQL, Auth/Content local, ArchUnit, outage harness và CI credential/whitespace gate. `evals.md` đối chiếu bằng chứng CI trên `090cea5` với từng phần contract còn mở. Quyết định: chỉ sửa tài liệu sai lệch ở lát cắt này, không đổi API/schema hoặc suy ra E0 Done từ CI xanh. Foundation chưa Done: Compose chưa có worker service độc lập; structured logging/correlation, formatter/linter và một số eval fresh-checkout/startup còn mở. Full secret/history scan chưa có; scanner hiện tại chỉ kiểm mẫu trên file Git đang theo dõi. Review độc lập của PR #3/#4 cũng chưa được ghi nhận.

Kiểm tại working tree `codex/008-foundation-evidence` ngày 04/12/2026: `node --test evals/check-repo-secrets.test.mjs` exit 0, 5/5; `node evals/check-repo-secrets.mjs` exit 0; `git diff --check` exit 0. Đây là thay đổi tài liệu, không chạy lại Maven/npm/Compose tại local; kết quả CI 4/4 trong `evals.md` thuộc commit cha `090cea5`. Sau commit, cần kiểm CI trên SHA mới và ghi link PR/run ở phần review hoặc handoff kế tiếp.

Bước tiếp theo: chọn đúng một gate E0 còn mở, bổ sung acceptance/eval trước khi code, kiểm với lệnh tái lập được và review. Không sửa dữ liệu production hoặc gọi local demo là pilot/MVP. `apps/web/dist/` và `artifacts/` là file chưa theo dõi ở workspace hiện tại, giữ nguyên.
