# Handoff — DB outage error

Ngày cập nhật: 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0003](../../docs/adr/0003-demo-db-outage-error.md) trước khi tiếp tục.

## Thay đổi

- `ApiErrors` chỉ áp dụng cho DemoController và ánh xạ lỗi tài nguyên DB/khởi tạo transaction thành 503 với code `DEPENDENCY_UNAVAILABLE`. `ApiErrorResponse` giữ JSON `code,message,requestId` cho lỗi hiện có.
- DemoController mô tả 503 trong OpenAPI. Client TypeScript có `ApiErrorBody` và giữ `requestId` trong `ApiProblem`; hành vi retry cùng ID giữ nguyên.
- Contract demo ở workstream 001 được bổ sung; CI compose-smoke gọi outage eval mới.
- `check-db-outage-contract.ps1` dừng DB local, kiểm 4 endpoint, luôn khởi động lại DB và xác nhận review retry sau phục hồi.

## Bằng chứng

Xem [evals](evals.md): Maven 13/13, frontend 8/8 và build, Docker build JDK 21, outage contract và smoke đều exit 0. [PR #1 draft](https://github.com/nguyendingluong20225878/JaLish/pull/1) ở commit code `a411991`; [PR CI run 46603354253](https://github.com/nguyendingluong20225878/JaLish/actions/runs/46603354253) success trên Temurin 21.0.13, backend/frontend/Compose đều xanh. Compose local có db healthy.

## Còn mở

- Người phụ trách API review ADR 0003, nhất là tên code `DEPENDENCY_UNAVAILABLE` và phạm vi mapping. Chưa đánh dấu task Done.
- PR còn Draft và chưa có review chấp thuận; ADR 0003 vẫn Proposed. Không đánh dấu task Done chỉ vì CI xanh.
- Chưa đo pool cạn dưới tải và lỗi sau commit/trước ACK. Không suy ra thao tác thất bại từ 503; retry cùng ID vẫn là cách phân giải.
- Workstream 002 đã có CI xanh nhưng tiếp tục chờ review; workstreams 000/001 có các gate UI/người học riêng. PR có change set nền 000/001 vì `main` chưa có ứng dụng chạy được; 142 ảnh/bản build vẫn untracked ở local.

## Bước tiếp theo

Người phụ trách review ADR 0003 và PR #1, nhất là phạm vi exception, code `DEPENDENCY_UNAVAILABLE` và retry cùng eventId khi chưa ACK. Sau review, cập nhật ADR/task status; tiếp tục các gate mở của workstream 001.
