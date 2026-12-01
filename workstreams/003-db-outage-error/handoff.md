# Handoff — DB outage error

Ngày cập nhật: 01/12/2026. Đọc [intent](intent.md), [spec](spec.md), [plan](plan.md), [tasks](tasks.md), [evals](evals.md) và [ADR 0003](../../docs/adr/0003-demo-db-outage-error.md) trước khi tiếp tục.

## Thay đổi

- `ApiErrors` chỉ áp dụng cho DemoController và ánh xạ lỗi tài nguyên DB/khởi tạo transaction thành 503 với code `DEPENDENCY_UNAVAILABLE`. `ApiErrorResponse` giữ JSON `code,message,requestId` cho lỗi hiện có.
- DemoController mô tả 503 trong OpenAPI. Client TypeScript có `ApiErrorBody` và giữ `requestId` trong `ApiProblem`; hành vi retry cùng ID giữ nguyên.
- Contract demo ở workstream 001 được bổ sung; CI compose-smoke gọi outage eval mới.
- `check-db-outage-contract.ps1` dừng DB local, kiểm 4 endpoint, luôn khởi động lại DB và xác nhận review retry sau phục hồi.

## Bằng chứng

Xem [evals](evals.md): Maven 13/13, frontend 8/8 và build, Docker build JDK 21, outage contract và smoke đều exit 0. Compose hiện có db healthy. Remote CI chưa chạy.

## Còn mở

- Người phụ trách API review ADR 0003, nhất là tên code `DEPENDENCY_UNAVAILABLE` và phạm vi mapping. Chưa đánh dấu task Done.
- Remote CI JDK 21 và compose-smoke mới cần run thật; repo có nhiều thay đổi chưa commit từ trước nên chưa tạo commit/PR tự động.
- Chưa đo pool cạn dưới tải và lỗi sau commit/trước ACK. Không suy ra thao tác thất bại từ 503; retry cùng ID vẫn là cách phân giải.
- Workstream 002 tiếp tục chờ CI/review riêng; workstreams 000/001 có các gate UI/người học riêng.

## Bước tiếp theo

Rà diff và ADR, chuẩn bị change set có nguồn gốc rõ để chạy remote CI. Sau khi CI và review đạt, cập nhật `evals.md` và task status; tiếp tục các gate mở của workstream 001.
