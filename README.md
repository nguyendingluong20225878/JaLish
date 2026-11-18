# JaLish

JaLish giúp người Việt đã có nền tảng tiếng Nhật và tiếng Anh học trực tiếp giữa hai ngôn ngữ qua **nghĩa trong ngữ cảnh**, ví dụ và ôn tập hai chiều. Nội dung học không dùng bản dịch tiếng Việt.

Đây là **bộ khung ADLC và baseline đặc tả**, chưa có ứng dụng hay API chạy được. Quyết định triển khai chi tiết nằm trong [đặc tả hệ thống](docs/spec/system-spec.md); khi có bất đồng, tạo ADR và cập nhật contract trước khi code.

## Bắt đầu

1. Đọc [intent.md](intent.md), [đặc tả](docs/spec/system-spec.md), rồi [sổ tay ADLC chi tiết](docs/adlc/jalish-adlc-handbook.md) và [quy trình ngắn](docs/adlc/operating-model.md).
   Với task giao diện, đọc thêm [hướng dẫn UI/UX cho Codex](docs/uiux/ai-uiux-guide.md).
2. Bắt đầu với [workstream 000 Foundation](workstreams/000-foundation/intent.md): hoàn thiện spec của lát cắt, plan, tasks và evals trước khi triển khai.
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
├── apps/                            Flutter learner và CMS (sẽ tạo)
├── backend/                         .NET API, worker, tests (sẽ tạo)
├── content/                         Học liệu được biên tập, import (sẽ tạo)
├── infra/                           Compose, IaC, CI (sẽ tạo)
├── evals/                           Bộ kiểm chứng xuyên tính năng (sẽ tạo)
└── ops/                             Runbook, sự cố, tín hiệu production
```

Nguồn Page: https://chatgpt.com/space/page_ab9af5233fd881919aa9f1d42457bdc9. File trong repo là bản được quản lý phiên bản kể từ lúc khởi tạo.
