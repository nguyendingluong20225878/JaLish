# Assessment — 03/12/2026

| Bằng chứng | Kết luận |
|---|---|
| `.github/workflows/demo-slice.yml` có `git diff --check` ở cuối frontend job sau `actions/checkout` | Checkout sạch không có working-tree diff, nên step có thể xanh dù commit của PR chứa trailing whitespace. |
| Workflow chỉ trigger `pull_request` và `push` vào `main` | Cần kiểm toàn bộ patch PR hoặc mọi commit trong push; chỉ `HEAD^` là thiếu khi push nhiều commit. |
| Workstream 006 đã thêm `credential-gate` và `needs` cho ba job khác | Đặt changed-line check tại job đầu tiên để fail nhanh. Giữ tên job để tránh đổi status check khi chưa kiểm được branch protection bên ngoài repo. |

Ưu tiên sửa sensor false-pass này bằng Git có sẵn; không thêm package hoặc formatter.
