# Handoff — Foundation

Ngày 04/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và các ADR liên quan trước khi tiếp tục E0.

Các lát cắt 001–007 đã tạo demo Spring/React/PostgreSQL, Auth/Content local, ArchUnit, outage harness và CI credential/whitespace gate. `evals.md` đối chiếu bằng chứng CI trên `090cea5` với từng phần contract còn mở. Quyết định: chỉ sửa tài liệu sai lệch ở lát cắt này, không đổi API/schema hoặc suy ra E0 Done từ CI xanh. Foundation chưa Done: Compose chưa có worker service độc lập; structured logging/correlation, formatter/linter và một số eval fresh-checkout/startup còn mở. Full secret/history scan chưa có; scanner hiện tại chỉ kiểm mẫu trên file Git đang theo dõi. Review độc lập của PR #3/#4 cũng chưa được ghi nhận.

Kiểm tại working tree `codex/008-foundation-evidence` ngày 04/12/2026: `node --test evals/check-repo-secrets.test.mjs` exit 0, 5/5; `node evals/check-repo-secrets.mjs` exit 0; `git diff --check` exit 0. Đây là thay đổi tài liệu, không chạy lại Maven/npm/Compose tại local; kết quả CI 4/4 trong `evals.md` thuộc commit cha `090cea5`. Sau commit, cần kiểm CI trên SHA mới và ghi link PR/run ở phần review hoặc handoff kế tiếp.

[PR #5 draft](https://github.com/nguyendingluong20225878/JaLish/pull/5) chứa lát cắt tài liệu trên `bb64f38`; [run 47168868328](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47168868328) success 4/4 trên đúng SHA này. Review độc lập vẫn mở, nên T008 chưa đánh dấu Done.

Nhánh kế tiếp `codex/009-compose-env-gate`: thêm phép kiểm Compose thiếu/có outbox key bằng env file tạm và nối vào `credential-gate`. Local chạy `node evals/check-compose-required-env.mjs` lần đầu exit 1 do sandbox không thấy Docker CLI ngoài workspace; chạy lại với quyền truy cập CLI exit 0. [PR #6 run 47169616165](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47169616165) trên `38e4557` success 4/4 job, gồm gate mới. T009 vẫn mở đến khi có review độc lập; phép kiểm mới không chứng minh Spring startup hoặc worker delivery.

Bước tiếp theo: chọn đúng một gate E0 còn mở, bổ sung acceptance/eval trước khi code, kiểm với lệnh tái lập được và review. Không sửa dữ liệu production hoặc gọi local demo là pilot/MVP. `apps/web/dist/` và `artifacts/` là file chưa theo dõi ở workspace hiện tại, giữ nguyên.

Nhánh `codex/010-migration-restart-gate` từ `0a78000`: T010 thêm PostgreSQL embedded fresh-migration test (local exit 0 sau sửa API Flyway) và CI Compose restart check trên runner riêng. Full Maven local exit 0, 22/22 test trên PostgreSQL thật; PowerShell parser exit 0. [PR #7 run 47173467840](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47173467840) trên `1b54c3e` success 4/4; step restart riêng success. Chuỗi PR Draft hiện là `main → #1 → #2 → #3 → #4 → #5 → #6 → #7`; chưa có review độc lập được ghi nhận. Không chạy restart script trên volume demo local và không đánh dấu T010 Done trước review.
