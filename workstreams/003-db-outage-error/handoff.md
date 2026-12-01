# Handoff — DB outage error

Ngày cập nhật: 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0003](../../docs/adr/0003-demo-db-outage-error.md) trước khi tiếp tục.

## Thay đổi

- `ApiErrors` chỉ áp dụng cho DemoController và ánh xạ lỗi tài nguyên DB/khởi tạo transaction thành 503 với code `DEPENDENCY_UNAVAILABLE`. `ApiErrorResponse` giữ JSON `code,message,requestId` cho lỗi hiện có.
- Sau review kỹ thuật: `DependencyAwareDemoService` ở Infrastructure phân loại hai loại lỗi DB/transaction và ném `DemoDependencyUnavailable` thuộc Application; `ApiErrors` không còn import Spring DAO/transaction. ArchUnit chặn dependency sai này.
- DemoController mô tả 503 trong OpenAPI. Client TypeScript có `ApiErrorBody` và giữ `requestId` trong `ApiProblem`; hành vi retry cùng ID giữ nguyên.
- Contract demo ở workstream 001 được bổ sung; CI compose-smoke gọi outage eval mới.
- `check-db-outage-contract.ps1` dừng DB local, kiểm 4 endpoint, luôn khởi động lại DB và xác nhận review retry sau phục hồi.

## Bằng chứng

Xem [evals](evals.md): Maven 13/13, frontend 8/8 và build, Docker build JDK 21, outage contract và smoke đều exit 0. [PR #1 draft](https://github.com/nguyendingluong20225878/JaLish/pull/1) ở commit code `a411991`; [PR CI run 46603354253](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603354253) success trên Temurin 21.0.13, backend/frontend/Compose đều xanh. Compose local có db healthy.

01/12/2026 sau sửa ranh giới: local Maven/PostgreSQL 13/13, Docker build JDK 21, outage harness 003 và smoke demo exit 0. Lỗi SQL trigger trong rollback test không bị phân loại thành dependency tạm thời. [PR run 46605667949](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46605667949) attempt 2 success sau lỗi Maven Central HTTP 429 ở attempt 1; run trên commit sửa mới còn chờ.

[PR run 46608468011](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46608468011) trên `43e00d7` success cả ba job, gồm outage contract trên JDK 21/Compose remote.

## Còn mở

- Chủ dự án đã chấp nhận ADR 0003, code `DEPENDENCY_UNAVAILABLE` và phạm vi mapping cho local demo ngày 01/12/2026. Chưa đánh dấu task Done vì review diff PR vẫn mở.
- PR còn Draft và chưa có review diff chấp thuận. CI xanh và quyết định contract đã chốt không thay thế review implementation.
- Chưa đo pool cạn dưới tải và lỗi sau commit/trước ACK. Không suy ra thao tác thất bại từ 503; retry cùng ID vẫn là cách phân giải.
- Workstream 002 đã có CI xanh và quyết định timeout cho local demo, nhưng tiếp tục chờ review diff; workstreams 000/001 có các gate UI/người học riêng. PR có change set nền 000/001 vì `main` chưa có ứng dụng chạy được; 142 ảnh/bản build vẫn untracked ở local.

## Bước tiếp theo

Người phụ trách review diff PR #1, nhất là phạm vi exception và retry cùng eventId khi chưa ACK. Sau review, cập nhật task status; tiếp tục các gate mở của workstream 001.
