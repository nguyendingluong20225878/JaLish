# Handoff — Account onboarding

Ngày 04/12/2026. Branch `codex/013-account-onboarding` xếp trên PR #9.

Đã thêm `ProfileEditor` vào trang Account cho learner đã đăng nhập: direction hai chiều, hai level nullable, timezone, goal, save theo version và reload khi stale/không rõ kết quả. Auth API dùng helper refresh 401. Password được xóa sau register/login thành công và sign out, profile ẩn dù logout chưa được server xác nhận. Web 13/13 test, build đạt tại working tree; chi tiết trong `evals.md`.

Visual QA: đã mở và xem `/account` signed-out desktop. Docker daemon không chạy, nên form sau login, responsive/zoom 200% và kiểm screen reader chưa có bằng chứng. Cần bật môi trường local/staging riêng, đăng nhập bằng fixture an toàn, kiểm screenshot 320/768/1280, keyboard, focus, text scale và trạng thái stale/network trước khi Done. Review độc lập Auth/UI vẫn mở. Không stage `apps/web/dist/` hay `artifacts/`.

CI của code head `c2eb672`: [run 47295422038](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47295422038) success 4/4 job. Đây không phải review UI/Auth hoặc screenshot của form.
