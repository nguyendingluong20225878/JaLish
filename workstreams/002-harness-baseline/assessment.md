# Đánh giá JaLish trước khi thêm harness gate

Ngày rà soát: 30/11/2026. Đây là ảnh chụp trạng thái repo tại thời điểm đánh giá; xem `evals.md` để biết kết quả lệnh chạy trong workstream này.

| Lớp harness | Bằng chứng hiện có | Khoảng trống có tác động |
|---|---|---|
| Nguồn quyết định | `AGENTS.md`, `intent.md`, product/system spec, ADR 0001, workstreams 000/001 | Tài liệu đã chỉ ranh giới, nhưng chưa có gate tự động bắt dependency sai. |
| Task và handoff | Workstream 001 có intent, spec, plan, tasks, evals và ảnh UI | Tasks chưa đánh dấu Done; evals còn screen reader, offline/stale thật, người học thật và remote CI. |
| Code và contract | React demo → Spring Boot → PostgreSQL; OpenAPI và TypeScript DTO | Đây là local demo, không phải auth/CMS/FSRS hay pilot có học liệu duyệt. |
| Evals backend | `DemoSlicePostgresTest` có bảy test trên PostgreSQL thật | Chưa có architecture test. API `HealthController` đang truy vấn `JdbcTemplate` trực tiếp, trái hướng API → Application đã chốt. |
| CI | Workflow `demo-slice.yml` chạy backend/frontend/compose smoke | Chưa có bằng chứng remote CI run. Workflow gọi `mvn test`, nên test kiến trúc mới sẽ vào cùng gate khi được chạy từ xa. |
| Operate | Local start/smoke scripts và README | Foundation evals vẫn TODO ở nhiều gate; chưa thể gọi E0 hoàn tất. |

## Kết luận và thứ tự đề xuất

1. **Làm ngay trong workstream này:** tách readiness query khỏi API và thêm ArchUnit vào `mvn test`. Đây là rủi ro rõ, phạm vi nhỏ, không cần quyết định API/schema mới.
2. **Sau đó:** chạy remote CI trên branch/PR và ghi link run; thực hiện screen reader, offline/stale thật, zoom đo được và 3–5 buổi với người học cho workstream 001. Không tự chuyển trạng thái Done.
3. **Khi E0/001 có bằng chứng:** mở lát cắt P1 tiếp theo theo product spec, chốt contract activity/assessment trước code; tránh mở rộng N5–N1 bằng mock.

## Tài liệu để bám sát

- [OpenAI — Harness engineering](https://openai.com/index/harness-engineering/): đưa tri thức và ràng buộc vào môi trường làm việc của agent; đây là case study, không phải tiêu chuẩn JaLish.
- [Anthropic — Effective harnesses for long-running agents](https://www.anthropic.com/research/effective-harnesses-for-long-running-agents): checkpoint/handoff giữa phiên.
- [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html): dependency rules và JUnit integration.
- [Testcontainers Spring Boot guide](https://testcontainers.com/guides/testing-spring-boot-rest-api-using-testcontainers/): lựa chọn cho PostgreSQL test sau này; hiện JaLish đã kiểm DB thật bằng embedded PostgreSQL/service CI.
