# JaLish

JaLish giúp người Việt đã có nền tảng tiếng Nhật và tiếng Anh học trực tiếp giữa hai ngôn ngữ qua **nghĩa trong ngữ cảnh**, ví dụ và ôn tập hai chiều. Nội dung học không dùng bản dịch tiếng Việt.

Repo có baseline ADLC, một **prototype/local demo slice** cho unit N5 `Self-introduction`, cùng các lát cắt Auth/Content đang phát triển. Học liệu mẫu chưa duyệt, không phải pilot hay MVP công khai. Phạm vi học và phát hành nằm trong [đặc tả chương trình học](docs/spec/product-learning-spec.md); [đối chiếu ba repo tham khảo](docs/research/reference-repos-audit.md) ghi tính năng và nguồn dữ liệu có thể áp dụng; quyết định kỹ thuật hiện có nằm trong [đặc tả hệ thống](docs/spec/system-spec.md); khi có bất đồng, tạo ADR và cập nhật contract trước khi code.

## Chạy prototype và local slice

- Yêu cầu: Docker Compose cho đường chạy đầy đủ. Phiên bản được khóa: Node `22.14.0`, npm lockfile, Java `21`, Maven `3.9.9`, Spring Boot `3.5.7`, PostgreSQL image `17.12`.
- Từ thư mục gốc trên PowerShell: `./infra/start-demo.ps1` (tìm Docker Desktop CLI cả khi chưa có trong PATH), rồi mở `http://127.0.0.1:5173/`. Trên máy khác có Docker trong PATH: `docker compose -f infra/compose.yaml up --build -d`. Chọn **Clickable preview** để thử flow không lưu, hoặc **Connected demo** để dùng Spring API/PostgreSQL. Cổng web chỉ bind `127.0.0.1`. Mật khẩu trong Compose là giá trị demo công khai; đặt `JALISH_DB_PASSWORD` qua `infra/.env` riêng nếu dùng máy chung. Không dùng cấu hình demo này trên môi trường công khai.
- Không có Docker: `cd apps/web`, `npm ci`, `npm run dev`; preview bấm được ở `http://localhost:5173/`. Connected demo cần PostgreSQL và backend riêng với `JALISH_DEMO_ENABLED=true` rồi chạy `mvn spring-boot:run` trong `backend/`.
- E3 Self-introduction ở PR #11 mới là prototype dev-only tại `http://localhost:5173/e3-prototype.html`; không dùng Auth/Content/demo API và không lưu tiến độ. ADR 0006 cho phép code API/schema trong PR draft với fixture test/PostgreSQL; Publisher khác tác giả và reviewer kỹ thuật độc lập vẫn cần trước merge hoặc học thử. Contract và bằng chứng ở [workstream E3](workstreams/011-e3-self-introduction/intent.md). Account UI fixture riêng ở `/account-fixture.html?profile=new` hoặc `saved`, cũng chỉ dùng để kiểm màn hình khi thiếu backend.
- PR draft Content CMS E3 có `/api/v1/cms/units` và workflow revision cho một unit/một MCQ; **không có learner GET/attempt/progress**. `JALISH_LEARNING_LOCAL_PUBLISH_ENABLED` mặc định `false`; test PostgreSQL cô lập bật flag để kiểm publish guard bằng fixture, không seed học liệu thật. Xem [spec E3](workstreams/011-e3-self-introduction/spec.md) và chạy `mvn -B '-Dtest=LearningContentPostgresTest,FoundationMigrationTest' test` trong `backend/`.
- PR draft POST attempt/progress E3 thêm `POST /api/v1/learning/activities/{activityId}/attempts` (một MCQ, idempotent theo `attemptId` của từng learner, `baseVersion`, 410 khi revision thu hồi) và migration V9; GET trả progress đã commit của learner. Vẫn không có UI học kết nối API hay học liệu thật; publish local mặc định khóa. Kiểm bằng `mvn -B '-Dtest=LearningAttemptPostgresTest' test` trong `backend/`.
- PR draft UI học E3 thêm `/learn`: Account đã lưu profile `en → ja` → unit → MCQ → result → review, chỉ dùng learner GET/POST thật. Với catalog mặc định, trang hiện "No reviewed unit yet". Trang dev-only `/learn-fixture.html?load=ok&submit=ack|hang|lost|stale|retired` (hoặc `load=404|401|403|503`) dùng response giả để kiểm giao diện; không phải Auth end-to-end.
- API có `/health/live`, `/health/ready`, `/v3/api-docs` và `/swagger-ui.html`. Demo endpoint chỉ đăng ký khi `JALISH_DEMO_ENABLED=true`; schema/contract nằm ở [workstream 001](workstreams/001-n5-slice/spec.md).
- Smoke test khi Compose đã chạy: `./evals/smoke-demo.ps1`. Dừng service bằng `docker compose -f infra/compose.yaml stop` (giữ volume demo).
- Kiểm chứng: `cd apps/web && npm ci && npm test && npm run build`; `cd backend && mvn test` (tự khởi PostgreSQL 17.11 thật nếu không có `JALISH_TEST_DB_URL`; CI dùng service PostgreSQL 17.12); ở gốc `node --test evals/check-repo-secrets.test.mjs`, `node evals/check-repo-secrets.mjs`, `node evals/check-compose-required-env.mjs` (cần Docker Compose CLI, không khởi container), `git diff --check`. Với Compose đang chạy, dùng `./evals/smoke-demo.ps1` và `./evals/smoke-auth.ps1`. Kết quả, giới hạn thực tế nằm trong `workstreams/*/evals.md`.
- Kiểm riêng migration trên PostgreSQL thử nghiệm mới: từ `backend/`, chạy `mvn -B '-Dtest=FoundationMigrationTest' test`. CI còn chạy `./evals/check-migration-restart.ps1` sau smoke trên Compose của runner riêng; script này restart API nên chỉ chạy thủ công trên môi trường thử nghiệm được phép gián đoạn.
- API trả `X-Request-Id` do server tạo; với lỗi JSON, ID này trùng `requestId` trong body. Console backend dùng JSON có `service.name=jalish-api` và `requestId` cho log request. Khi Compose thử nghiệm đang chạy, kiểm bằng `./evals/check-structured-logs.ps1`; không đưa log chứa dữ liệu thực vào tài liệu hoặc issue.

## Tiếp tục một phiên agent

1. Chạy `git status --short`, `git branch --show-current`, `git worktree list` và xem `git log -5 --oneline`. Không stage, ghi đè hoặc xóa thay đổi/file chưa theo dõi của phiên khác. `apps/web/dist/` và `artifacts/` có thể là kết quả build/ảnh tại local.
2. Chọn workstream theo task: [Foundation](workstreams/000-foundation/intent.md), [prototype N5](workstreams/001-n5-slice/intent.md), [Auth](workstreams/004-auth/intent.md), [Content](workstreams/005-content/intent.md), [agent harness](workstreams/006-agent-harness/intent.md), [changed-line gate](workstreams/007-changed-line-gate/intent.md), [observability/review](workstreams/008-observability-review/intent.md), [profile contract](workstreams/009-profile-contract/intent.md), [account onboarding](workstreams/010-account-onboarding/intent.md) hoặc [E3 Self-introduction](workstreams/011-e3-self-introduction/intent.md). Đọc các nguồn bắt buộc trong `AGENTS.md`, rồi `intent.md`, `spec.md`, `plan.md`, `tasks.md`, `evals.md`, `handoff.md` của workstream nếu có và ADR liên quan. Chỉ mở thêm tài liệu chuyên sâu khi task cần.
3. Làm một lát cắt, chạy gate liên quan và ghi lệnh, exit code, kết quả, giới hạn vào `evals.md`; cập nhật `handoff.md` với việc đã làm, việc tiếp theo và điều đang vướng. CI của commit cũ không xác nhận working tree hiện tại. Task chỉ Done sau eval và review theo [operating model](docs/adlc/operating-model.md).
4. Khi có người/agent khác sửa cùng khu vực hoặc cần thử thay đổi có rủi ro, dùng branch/worktree riêng từ commit đã kiểm; không đưa file chưa commit sang worktree mới. Với thay đổi nhỏ trên branch sạch, worktree bổ sung không bắt buộc.

## Bắt đầu

1. Đọc [intent.md](intent.md), [đặc tả chương trình](docs/spec/product-learning-spec.md), [đặc tả hệ thống](docs/spec/system-spec.md), rồi [sổ tay ADLC chi tiết](docs/adlc/jalish-adlc-handbook.md) và [quy trình ngắn](docs/adlc/operating-model.md).
   Với task giao diện, đọc thêm [hướng dẫn UI/UX cho Codex](docs/uiux/ai-uiux-guide.md).
2. Đọc ADR và workstream tương ứng với task hiện tại. Với demo N5, dùng [ADR local demo](docs/adr/0002-local-demo-slice.md) và [workstream 001](workstreams/001-n5-slice/intent.md); với Auth/Content, dùng ADR 0004/0005 và workstream 004/005. Copy UI đang là đề xuất thử nghiệm, chưa chốt cho sản phẩm chính thức.
3. Mỗi task tạo một branch/PR riêng; cập nhật tài liệu, code và test trong cùng thay đổi. Chỉ đánh dấu xong khi có bằng chứng đạt eval.
4. Auth/Content và E3 Self-introduction đã có workstream. E3 tách Content CMS, learner GET, POST attempt/progress và web tích hợp thành các PR draft xếp tầng; Review và Release vẫn cần lát cắt riêng. Learner GET và POST attempt chỉ làm việc với nội dung published khi local publish được bật; không có học liệu published trong catalog mặc định.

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
│   ├── 000-foundation/             Intent → spec → plan → tasks → evals
│   └── 001–007/                   Các lát cắt và handoff liên quan
├── apps/web/                        React prototype/local connected demo
├── backend/                         Spring Boot local demo, Auth/Content, migration và tests
├── content/                         Hướng dẫn học liệu; chưa có corpus được duyệt
├── infra/                           Compose và script chạy local
├── evals/                           Smoke và credential gate xuyên workstream
└── ops/                             Runbook, sự cố, tín hiệu production
```

Nguồn Page: https://chatgpt.com/space/page_ab9af5233fd881919aa9f1d42457bdc9. File trong repo là bản được quản lý phiên bản kể từ lúc khởi tạo.
