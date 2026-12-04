# Handoff — Profile contract

Ngày 04/12/2026. Branch `codex/012-profile-contract` trên head PR #8 `939e7b9`.

Đã siết enum/null và IANA timezone ở service, thêm OpenAPI request DTO, client union và V6 CHECK `NOT VALID`; đồng bộ system/auth spec. PostgreSQL migration giữ nguyên legacy rows, test xác nhận SQL trực tiếp với level sai bị chặn ở row mới. Full Maven 25/25, web test/build và scanner đạt tại working tree; chi tiết trong `evals.md`.

Tiếp theo: review độc lập Auth/security/UX, đếm legacy rows rồi quyết định chuẩn hóa và validate constraint trước production. Không coi PR #8 success là bằng chứng cho code profile. Không stage `apps/web/dist/` hoặc `artifacts/`.

CI của code head `116c5b1` đã thành công 4/4 job trong [run 47292781436](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47292781436). Review độc lập và legacy audit vẫn mở.
