# JaLish

JaLish giúp người Việt đã có nền tảng tiếng Nhật và tiếng Anh học trực tiếp giữa hai ngôn ngữ qua **nghĩa trong ngữ cảnh**, ví dụ và ôn tập hai chiều. Nội dung học không dùng bản dịch tiếng Việt.

Repo có baseline ADLC và một **prototype/local demo slice** cho unit N5 `Self-introduction`. Đây là học liệu mẫu chưa duyệt, không phải pilot hay MVP công khai. Phạm vi học và phát hành nằm trong [đặc tả chương trình học](docs/spec/product-learning-spec.md); [đối chiếu ba repo tham khảo](docs/research/reference-repos-audit.md) ghi tính năng và nguồn dữ liệu có thể áp dụng; quyết định kỹ thuật hiện có nằm trong [đặc tả hệ thống](docs/spec/system-spec.md); khi có bất đồng, tạo ADR và cập nhật contract trước khi code.

## Chạy prototype và local slice

- Yêu cầu: Docker Compose cho đường chạy đầy đủ. Phiên bản được khóa: Node `22.14.0`, npm lockfile, Java `21`, Maven `3.9.9`, Spring Boot `3.5.7`, PostgreSQL image `17.12`.
- Từ thư mục gốc trên PowerShell: `./infra/start-demo.ps1` (tìm Docker Desktop CLI cả khi chưa có trong PATH), rồi mở `http://127.0.0.1:5173/`. Trên máy khác có Docker trong PATH: `docker compose -f infra/compose.yaml up --build -d`. Chọn **Clickable preview** để thử flow không lưu, hoặc **Connected demo** để dùng Spring API/PostgreSQL. Cổng web chỉ bind `127.0.0.1`. Mật khẩu trong Compose là giá trị demo công khai; đặt `JALISH_DB_PASSWORD` qua `infra/.env` riêng nếu dùng máy chung. Không dùng cấu hình demo này trên môi trường công khai.
- Không có Docker: `cd apps/web`, `npm ci`, `npm run dev`; preview bấm được ở `http://localhost:5173/`. Connected demo cần PostgreSQL và backend riêng với `JALISH_DEMO_ENABLED=true` rồi chạy `mvn spring-boot:run` trong `backend/`.
- API có `/health/live`, `/health/ready`, `/v3/api-docs` và `/swagger-ui.html`. Demo endpoint chỉ đăng ký khi `JALISH_DEMO_ENABLED=true`; schema/contract nằm ở [workstream 001](workstreams/001-n5-slice/spec.md).
- Smoke test khi Compose đã chạy: `./evals/smoke-demo.ps1`. Dừng service bằng `docker compose -f infra/compose.yaml stop` (giữ volume demo).
- Kiểm chứng: `cd apps/web && npm ci && npm test && npm run build`; `cd backend && mvn test` (tự khởi PostgreSQL 17.11 thật nếu không có `JALISH_TEST_DB_URL`; CI dùng service PostgreSQL 17.12); ở gốc `git diff --check`. Xem kết quả thực tế và giới hạn trong [evals](workstreams/001-n5-slice/evals.md).

## Bắt đầu

1. Đọc [intent.md](intent.md), [đặc tả chương trình](docs/spec/product-learning-spec.md), [đặc tả hệ thống](docs/spec/system-spec.md), rồi [sổ tay ADLC chi tiết](docs/adlc/jalish-adlc-handbook.md) và [quy trình ngắn](docs/adlc/operating-model.md).
   Với task giao diện, đọc thêm [hướng dẫn UI/UX cho Codex](docs/uiux/ai-uiux-guide.md).
2. Đọc [ADR stack/platform](docs/adr/0001-stack-and-platform.md), [ADR local demo](docs/adr/0002-local-demo-slice.md), [workstream 001](workstreams/001-n5-slice/intent.md) và [workstream 000 Foundation](workstreams/000-foundation/intent.md). Copy UI đang là đề xuất thử nghiệm, chưa chốt cho sản phẩm chính thức.
3. Mỗi task tạo một branch/PR riêng; cập nhật tài liệu, code và test trong cùng thay đổi. Chỉ đánh dấu xong khi có bằng chứng đạt eval.
4. Sau Foundation, mở workstream tiếp theo cho Auth, Content, Learning, Review, Progress và Release theo backlog E1–E6 của đặc tả.

## Cấu trúc

```text
JaLish/
├── intent.md                       Ý định sản phẩm và giới hạn
├── AGENTS.md                       Hướng dẫn agent dùng Codex
├── docs/
│   ├── spec/system-spec.md         Đặc tả hệ thống baseline
│   ├── adlc/operating-model.md     Quy trình artifact, gate, trách nhiệm
│   ├── adlc/jalish-adlc-handbook.md  Sổ tay thực thi ADLC
│   ├── adr/                       Quyết định kiến trúc có phiên bản
│   └── uiux/ai-uiux-guide.md      Hướng dẫn thiết kế, Figma, kiểm tra UI
├── workstreams/
│   └── 000-foundation/             Intent → spec → plan → tasks → evals
├── apps/web/                        React prototype/local connected demo
├── backend/                         Spring Boot demo API, migration và tests
├── content/                         Học liệu được biên tập, import (sẽ tạo)
├── infra/                           Compose, IaC, CI (sẽ tạo)
├── evals/                           Bộ kiểm chứng xuyên tính năng (sẽ tạo)
└── ops/                             Runbook, sự cố, tín hiệu production
```

Nguồn Page: https://chatgpt.com/space/page_ab9af5233fd881919aa9f1d42457bdc9. File trong repo là bản được quản lý phiên bản kể từ lúc khởi tạo.
