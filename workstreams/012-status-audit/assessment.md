# Đối chiếu trạng thái task 000–011 — 14/12/2026

Nhánh `codex/021-auto-night` (base `codex/020-e3-self-introduction-content` @ `d253a19`). Agent làm trong phiên tự chạy theo ticket 01 của phiên tự chạy; không sửa đặc tả hay ADR.

## Quy tắc áp dụng

Theo [AGENTS.md](../../AGENTS.md) và [operating model](../../docs/adlc/operating-model.md), một task chỉ được tick `[x]` khi có **cả** eval đạt **và** review theo operating model. Có code, test và CI xanh vẫn chưa đủ.

Nhãn trạng thái:
- `Done (có review)`: có eval và review được ghi lại.
- `Code xong, thiếu review/gate X`: đã có code và eval, nhưng còn thiếu review hoặc gate X.
- `Chưa làm`: chưa có code hoặc tài liệu.
- `Lỗi thời`: task không còn đúng với code hoặc quyết định hiện tại.

**Kết quả: không task nào đủ điều kiện tick.**
- Không workstream 000–010 nào ghi nhận review diff độc lập. Mọi handoff đều ghi "review độc lập vẫn mở".
- PR #1–#16 vẫn ở trạng thái Draft và chưa merge.
- Ở 011, gate nội dung nội bộ (ADR 0008) và review kỹ thuật bằng AI (ADR 0009) đã có. Tuy vậy, chữ ký T003 của chủ dự án và Publisher người thật vẫn mở (xem bên dưới).

Nguồn bằng chứng là `handoff.md` và `evals.md` của từng workstream, các test trong [backend/src/test](../../backend/src/test/java/app/jalish/), cùng các CI run được ghi ở đó. Agent không chạy lại CI cũ, nên số run lấy theo bản ghi.

## Bảng đối chiếu

| WS | Task | Bằng chứng | Trạng thái đề xuất |
|---|---|---|---|
| 000 | T001 SDK/runtime/image | README và Compose; CI JDK 21 ([000 evals](../000-foundation/evals.md)) | Code xong, thiếu review độc lập |
| 000 | T002 backend projects/dependency | [ArchitectureTest](../../backend/src/test/java/app/jalish/ArchitectureTest.java) | Code xong, thiếu review độc lập |
| 000 | T003 Compose + env example | `infra/compose.yaml`; job compose-smoke; credential gate | Code xong, thiếu review độc lập |
| 000 | T004 health, migration, PG tests | [HealthControllerTest](../../backend/src/test/java/app/jalish/HealthControllerTest.java), [FoundationMigrationTest](../../backend/src/test/java/app/jalish/FoundationMigrationTest.java) | Code xong, thiếu review độc lập |
| 000 | T005 OpenAPI, log, correlation ID | Xử lý ở 008 T002/T003 | Code xong, thiếu review độc lập (008) |
| 000 | T006 React skeleton/PWA | `apps/web`; test app shell | Code xong, thiếu review; chưa có screenshot/a11y |
| 000 | T007 CI + README checkout sạch | 4 job CI; chưa ghi lần kiểm README trên checkout sạch | Code xong, thiếu gate checkout sạch + review |
| 000 | T008 đối chiếu E0 | [000 handoff](../000-foundation/handoff.md) | Code xong, thiếu review |
| 000 | T009 outbox key gate | PR #6, run 47169616165 4/4 | Code xong, thiếu review độc lập |
| 000 | T010 migration/restart gate | PR #7, run 47173467840 4/4 | Code xong, thiếu review độc lập |
| 001 | T001 contract/ADR/fixture | ADR 0002; [001 spec](../001-n5-slice/spec.md) | Code xong, thiếu review |
| 001 | T002 prototype | [design](../001-n5-slice/design.md), [UI review](../001-n5-slice/ui-review-2026-11-19.md) | Code xong, thiếu screen reader/offline thật |
| 001 | T003 Spring Boot demo | [DemoSlicePostgresTest](../../backend/src/test/java/app/jalish/DemoSlicePostgresTest.java) | Code xong, thiếu review |
| 001 | T004 transaction + browser QA | PG test có; browser QA một phần | Code xong, thiếu gate browser/a11y + review |
| 001 | T005 3–5 người học | [001 evals](../001-n5-slice/evals.md): chưa có buổi nào | Chưa làm (cần chủ dự án) |
| 002 | T001 assessment | [002 assessment](../002-harness-baseline/assessment.md) | Code xong, thiếu review |
| 002 | T002 readiness qua Application | ArchitectureTest; PR #1 | Code xong, thiếu review độc lập |
| 002 | T003 architecture test | ArchitectureTest trong Maven test | Code xong, thiếu review độc lập |
| 002 | T004 chạy gate, ghi bằng chứng | [002 evals](../002-harness-baseline/evals.md) | Code xong, thiếu review |
| 002 | T005 đo readiness khi DB dừng | [check-readiness-outage.ps1](../002-harness-baseline/check-readiness-outage.ps1) | Code xong, thiếu review; chưa đo pool/P95 |
| 002 | T006 tránh CI chạy đôi | workflow `push` chỉ trên `main` | Code xong, thiếu review |
| 003 | T001 contract + ADR | ADR 0003 Accepted 01/12/2026 | Code xong, thiếu review diff |
| 003 | T002 map 503 + OpenAPI | PR #1, run 46608468011 | Code xong, thiếu review diff |
| 003 | T003 client DTO + outage eval | [check-db-outage-contract.ps1](../003-db-outage-error/check-db-outage-contract.ps1) | Code xong, thiếu review diff |
| 003 | T004 gate + review | CI xanh; review chưa có | Code xong, thiếu review |
| 003 | T005 ranh giới API→Application | ArchitectureTest | Code xong, thiếu review |
| 004 | T001 ADR 0004/contract | [ADR 0004](../../docs/adr/0004-browser-auth-boundary.md) | Code xong, thiếu review bảo mật |
| 004 | T002 migration auth + PG tests | PR #2, run 46836768707 | Code xong, thiếu review bảo mật |
| 004 | T003 register/verify/outbox | [VerificationMailWorkerLogTest](../../backend/src/test/java/app/jalish/infrastructure/VerificationMailWorkerLogTest.java) | Code xong, thiếu review bảo mật |
| 004 | T004 login/JWT/refresh/CSRF | CI 4/4; trial run 09/12 dùng CSRF thật | Code xong, thiếu review bảo mật |
| 004 | T005 `/users/me` ownership | Bổ sung ở 009 | Code xong, thiếu review bảo mật |
| 004 | T006 React auth/onboarding | Bổ sung ở 010 | Code xong, thiếu screenshot/a11y + review |
| 004 | T007 CI + review bảo mật | CI có; review độc lập chưa có | Code xong, thiếu review bảo mật độc lập |
| 005 | T001 ADR 0005 | ADR 0005 Proposed (license/role) | Code xong, ADR còn Proposed |
| 005 | T002 migration + immutability | [LearningContentPostgresTest](../../backend/src/test/java/app/jalish/LearningContentPostgresTest.java) | Code xong, thiếu review |
| 005 | T003 CMS + separation of duties | PR #2; trial 09/12 `created_by≠reviewed_by` | Code xong, thiếu review độc lập |
| 005 | T004 public published-only | PG tests no-draft-leak | Code xong, thiếu review |
| 005 | T005 OpenAPI/UI CMS | UI CMS unit chưa có (xem ticket 04) | Code xong một phần; thiếu UI CMS + a11y |
| 005 | T006 20 cặp được duyệt | [005 evals](../005-content/evals.md): 0 cặp được duyệt; packet 011 có 1 cặp | Chưa làm (cần nội dung + người duyệt) |
| 005 | T007 CI + review + handoff | CI có; review chưa có | Code xong, thiếu review |
| 006 | T001 assessment | [006 assessment](../006-agent-harness/assessment.md) | Code xong, thiếu review |
| 006 | T002 credential gate + fixture | `evals/check-repo-secrets*.mjs` | Code xong, thiếu review độc lập |
| 006 | T003 CI chạy gate | job credential-gate; run 47160283417 | Code xong, thiếu review độc lập |
| 006 | T004 eval local/CI + review | CI có; review chưa có | Code xong, thiếu review độc lập |
| 007 | T001 assessment | [007 assessment](../007-changed-line-gate/assessment.md) | Code xong, thiếu review |
| 007 | T002 CI patch check | PR #4, run 47160362272 | Code xong, thiếu review độc lập |
| 007 | T003 eval positive/negative | [007 evals](../007-changed-line-gate/evals.md) | Code xong, thiếu review |
| 007 | T004 CI + review | CI có; review chưa có | Code xong, thiếu review độc lập |
| 008 | T001 review có phạm vi PR #1–#7 | [008 evals](../008-observability-review/evals.md) (agent tự review) | Code xong, thiếu review độc lập |
| 008 | T002 request ID header = JSON | PR #8, run 47291453778 | Code xong, thiếu review độc lập |
| 008 | T003 log allowlist | VerificationMailWorkerLogTest | Code xong, thiếu review độc lập |
| 008 | T004 local/CI + review | CI có; review chưa có | Code xong, thiếu review độc lập |
| 009 | T001 contract null/enum/IANA | [009 spec](../009-profile-contract/spec.md) | Code xong, thiếu review |
| 009 | T002 service + DB guard + DTO | V6 CHECK `NOT VALID`; run 47292781436 | Code xong, thiếu review + audit legacy rows |
| 009 | T003 PG/API tests + CI | Maven 25/25 lúc đó; CI 4/4 | Code xong, thiếu review |
| 009 | T004 review + quyết định legacy | Chưa có | Chưa làm (cần reviewer + quyết định legacy) |
| 010 | T001 brief/state inventory | [010 spec](../010-account-onboarding/spec.md) | Code xong, thiếu review UI |
| 010 | T002 ProfileEditor | PR #10, run 47298255681 | Code xong, thiếu review UI |
| 010 | T003 component/browser/a11y | Component test có; screenshot sau login/zoom/screen reader chưa có | Code xong, thiếu gate screenshot/a11y |
| 010 | T004 review độc lập | Chưa có | Chưa làm |
| 011 | T001 brief/prototype/a11y | UI fixes #15 (3af69fd, run 47875787977); narrator do chủ dự án làm | Code xong, thiếu screen reader thực + người phụ trách UI |
| 011 | T002 Content owner + Publisher | Chữ ký ADR 0008 trên blob `5825a34` ([011 evals](../011-e3-self-introduction/evals.md)) | Đạt gate nội bộ (ADR 0008); thiếu Publisher người thật trước learner thật |
| 011 | T003 review kỹ thuật | [AI tech review](../011-e3-self-introduction/ai-tech-review-2026-12-08-ce474de-31dd703.md) theo ADR 0009 | Code xong; thiếu chữ ký T003 của chủ dự án |
| 011 | T004 Content CMS unit | PR #14; [SelfIntroductionPacketPostgresTest](../../backend/src/test/java/app/jalish/SelfIntroductionPacketPostgresTest.java) | Code xong, thiếu review/merge |
| 011 | T005a learner GET | PR #12/#13; PG tests | Code xong, thiếu review/merge |
| 011 | T005b attempt/progress | [LearningAttemptPostgresTest](../../backend/src/test/java/app/jalish/LearningAttemptPostgresTest.java); run 47815083372 | Code xong, thiếu review/merge; concurrency xem ticket 02 |
| 011 | T006 `/learn` UI | PR #15, web 38/38 | Code xong, thiếu screen reader + review |

## Lỗi thời

Không có task nào lỗi thời hẳn. Có một điểm chồng lấn: 000 T005 (log/correlation ID) và 004 T005/T006 (profile/onboarding) đã được làm tiếp ở 008/009/010. Khi review, nên đóng các task này cùng nhau thay vì làm lại.

## Việc cần người để tick

1. **Review diff độc lập cho chuỗi PR Draft #1–#16.** Ưu tiên review bảo mật cho Auth (004) và review transaction cho Content (005).
2. **Chủ dự án ký T003 (ADR 0009).** Sau đó có thể tick 011 T003 cho giai đoạn nội bộ.
3. **Publisher người thật** cho 011 T002 trước khi mời learner thật, và cho 20 cặp của 005 T006.
4. **Các buổi học thử với người học:** 3–5 người cho 001 T005 và cho 011.
5. **Quyết định xử lý legacy rows** cho 009 T004.

## Giới hạn

- Bằng chứng CI lấy theo bản ghi trong handoff và evals; agent không mở lại từng run cũ.
- "Có review" chỉ tính khi review được ghi lại trong repo. Review có thể đã diễn ra ngoài repo mà agent không thấy.
