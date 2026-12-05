# Plan — E3

1. **PR #11 draft hiện tại:** prototype không kết nối API, state inventory và contract; ghi quyết định 1A/2A/3A của chủ dự án trong ADR 0006 và checklist reviewer. Không publish nội dung hoặc code API/schema/activity E3.
2. **Trước PR code:** Content owner (vai trò Lead biên tập JA←EN) nộp hồ sơ học liệu tự soạn/quyền sử dụng và duyệt nguồn ngoài theo từng asset; xác nhận Publisher duyệt EN/JA khác tác giả. Auth/kiến trúc reviewer xác nhận contract ownership, replay, 410, `baseVersion`, race và kế hoạch PostgreSQL test/rollback. Ghi reviewer, ngày, revision/SHA và bằng chứng thực trong [checklist](review-checklist.md); chưa có bằng chứng thì giữ draft.
3. **PR triển khai nhỏ kế tiếp sau gate:** mở rộng Content CMS cho **một** unit Self-introduction và **một** activity `single_choice`: draft/review/publish revision, provenance và guard Publisher khác tác giả. Migration additive cho unit/activity revision và FK pair revision; OpenAPI, client DTO và PostgreSQL tests cho publish/draft isolation đi cùng PR. Không seed prototype/demo thành học liệu published; chưa làm attempt/progress trong PR này.
4. **PR sau đó:** API learner GET và POST attempt/progress gắn Auth principal theo 2A/3A; migration attempt/progress, OpenAPI/client DTO, PostgreSQL tests ownership, idempotency, `baseVersion`, race, 410 và transaction rollback trong cùng PR. Chỉ nối Account → unit/activity web, retry ID bền qua reload và browser E2E sau khi contract/API đã có.

Migration chỉ thêm bảng/constraint, không xóa dữ liệu; rollback code giữ schema mở rộng, không đảo migration đã có attempt. `demo_*` giữ riêng. Không triển khai khi gate Content/Auth ở bước 2 còn mở; PR #10 Auth/UI review vẫn là phụ thuộc cho E2E.

## PR code đầu tiên, phạm vi nhỏ

Content CMS cho một unit và một MCQ revision, chưa có learner attempt. Acceptance quan sát được trong môi trường thử: Editor chỉ tạo draft; Publisher khác tác giả chỉ duyệt khi hồ sơ quyền và kiểm EN/JA đủ; draft/thiếu quyền/không có người duyệt không lọt learner catalog; pair revision phải published; published revision bất biến. Evals: PostgreSQL thật cho constraint/publish guard/draft isolation, migration restart, OpenAPI ↔ client DTO, secret scan và review Content độc lập. Không đánh dấu học liệu thật published chỉ vì test fixture đi qua luồng publish.
