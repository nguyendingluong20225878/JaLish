# Sổ tay ADLC để xây và vận hành JaLish

**Trạng thái:** hướng dẫn thực thi, phiên bản 1.0, 17/11/2026.  
**Đối tượng:** chủ sản phẩm, developer, người biên tập Nhật–Anh, coding agent.  
**Nguồn chân lý sản phẩm:** [intent](../../intent.md) và [đặc tả hệ thống](../spec/system-spec.md). Nếu sổ tay này khác đặc tả, mở ADR hoặc sửa đặc tả trước khi triển khai.  
**Hiện trạng:** JaLish đang có tài liệu và Git baseline; chưa có React web app, Spring API, CI hay bộ học liệu 500 cặp. Những lệnh trong các mẫu dưới đây là hướng dẫn cho thời điểm tương ứng, không được báo là đã chạy.

## 1. ADLC ở JaLish là gì?

ADLC ở đây là **cách dùng coding agent để phát triển, kiểm chứng và vận hành phần mềm**. Agent làm việc trên artifact có phiên bản; con người định nghĩa mục tiêu, kiểm tra rủi ro và quyết định phát hành. Đây không phải yêu cầu nhúng AI agent vào ứng dụng học. Bản MVP JaLish không có AI quiz, chatbot, RAG hay Microsoft Foundry.

Chuỗi cho mỗi lát cắt:

```text
Tín hiệu/ý tưởng
→ intent.md (vấn đề, kết quả)
→ spec.md (hành vi và contract)
→ plan.md (thứ tự, phụ thuộc, rollback)
→ tasks.md (đơn vị có thể review)
→ evals.md (bằng chứng pass/fail)
→ code + tests + tài liệu
→ PR/review + CI
→ staging → production
→ telemetry/phản hồi → intent mới
```

Tài liệu toàn hệ thống ở `docs/spec/system-spec.md`; từng lát cắt đặt trong `workstreams/NNN-ten-ngan/`. Một thay đổi nhỏ có thể gộp intent/spec/plan vào một PR, nhưng phải giữ được mục tiêu, contract, cách kiểm chứng và lịch sử quyết định. Không biến ADLC thành việc điền biểu mẫu cho đủ.

### Bất biến của JaLish

1. Nội dung **học** không có bản dịch/gợi ý/đáp án tiếng Việt. Tiếng Việt có thể dùng ở tài khoản, trợ giúp và vận hành.
2. Cặp học là **sense EN ↔ sense JA trong ngữ cảnh**, có reading và ví dụ; không ghép từ theo chuỗi trùng bề mặt.
3. Bản revision đã xuất bản là bất biến. Sửa nghĩa tạo pair mới; sửa cách trình bày tạo revision mới theo §3–5 của đặc tả.
4. Lịch ôn EN→JA và JA→EN độc lập. Review dùng `eventId`, `baseVersion`, transaction và idempotency.
5. Người tạo nội dung không tự duyệt nội dung đó. MVP công khai cần 500 cặp có nguồn/giấy phép và người duyệt khác người tạo.
6. MVP chỉ cache nội dung đọc; đồng bộ **lượt ôn offline** là sau MVP. Mất mạng khi submit phải nói rõ kết quả chưa được server lưu.

## 2. Ai chịu trách nhiệm?

| Vai trò | Quyết định/chứng cứ phải cung cấp |
|---|---|
| Chủ sản phẩm | Chọn lát cắt, nêu người dùng/kết quả, chốt phạm vi MVP, chấp nhận thay đổi sản phẩm và release. |
| Tech lead (có thể là cùng một người ở dự án nhỏ) | Duyệt contract API/schema, kiến trúc, migration, rủi ro bảo mật và rollback. |
| Coding agent | Đọc đúng context, đề xuất plan, tạo diff, chạy test, báo lệnh/kết quả/giới hạn; không tự tuyên bố hoàn tất khi chưa có bằng chứng. |
| Người biên tập tiếng Anh và tiếng Nhật | Xác nhận sense, ngữ cảnh, reading, ví dụ, sắc thái, nguồn và giấy phép; một người khác người tạo duyệt trước publish. |
| Người chịu trách nhiệm vận hành | Kiểm tra staging, backup/restore, telemetry, rollback; xác nhận production. |

Nếu chỉ một người đang phát triển, họ có thể kiêm product và tech lead. **Điều kiện người duyệt khác người tạo đối với học liệu vẫn phải được đáp ứng** trước khi gọi là MVP công khai; cần mời người biên tập thứ hai hoặc điều chỉnh phạm vi phát hành qua quyết định có ghi nhận.

## 3. Thứ tự triển khai để tới một sản phẩm hoàn chỉnh

Đặc tả §11 định nghĩa E0–E6. Đây là thứ tự phụ thuộc, không phải lịch cố định. Mỗi epic phải tạo lát cắt đi xuyên giao diện, API, DB và test khi có thể.

| Giai đoạn | Kết quả quan sát được | Gate tối thiểu |
|---|---|---|
| **E0 Foundation** | Checkout sạch chạy được Compose, API/worker/DB, health/readiness, migration, OpenAPI, React PWA skeleton, CI. | [Workstream 000](../../workstreams/000-foundation/intent.md) và [evals](../../workstreams/000-foundation/evals.md) đạt. |
| **E1 Auth** | Đăng ký → xác minh email → onboarding → đăng nhập/refresh; role và ownership. | Test email retry, refresh token reuse, IDOR, rate limit, không lộ secret. |
| **E2 Content** | CMS tạo sense/pair/revision, gửi duyệt, xuất bản; learner search/đọc cặp đã duyệt. | Tối thiểu 20 cặp để thử luồng dọc; 100 cặp cho pilot nội bộ; 500 cặp đạt QA để phát hành công khai. |
| **E3 Learning** | Bài học, checkpoint, quiz chấm ở server, history; nội dung theo revision. | Không lộ đáp án ở GET; retry/đồng thời không cộng điểm hai lần. |
| **E4 Review** | Hai chiều, FSRS-6, due queue, review event và schedule. | Golden vectors, 10 retry cùng event chỉ một lần ghi, 2 thiết bị cùng version một commit, rollback khi DB lỗi. |
| **E5 Progress** | Dashboard, streak theo timezone, favorites, lịch sử. | Đối soát event/schedule, timezone không sửa lại ngày của sự kiện cũ. |
| **E6 Release** | Web responsive/PWA cho learner/CMS, audio và transcript bài nghe, accessibility, backup/restore, staging/prod. | Toàn bộ Definition of Done §11, tải pilot §9, bảo mật và review học liệu. |

**Lát cắt đầu tiên sau E0:** một cặp nghĩa được Editor tạo, Publisher khác người tạo duyệt, Learner tìm thấy, xem ví dụ và đánh dấu đã học. Sau đó mở rộng lên lesson và review. Cách này kiểm tra đường đi dữ liệu thật trước khi import 500 cặp.

### Quyết định cần chốt ở E0

[ADR 0001](../adr/0001-stack-and-platform.md) chốt Java Spring Boot, ReactJS web responsive/PWA, PostgreSQL và Docker. T001/T006 khóa JDK, Spring Boot, Node, PostgreSQL image, package manager và lockfiles; tạo `apps/web` với learner/admin route groups. Đừng chép version từ tutorial mà không chạy thử trên máy/CI.

## 4. Cách mở một workstream mới

Tạo `workstreams/NNN-slug/{intent,spec,plan,tasks,evals}.md`, dựa trên `000-foundation`.

### intent.md — một trang là đủ

- Ai gặp vấn đề gì? Hành vi hiện tại và mong muốn?
- Điều gì **trong** và **ngoài** lát cắt?
- Bất biến JaLish liên quan?
- Dấu hiệu hoàn thành mà người dùng hoặc operator nhìn thấy?
- Câu hỏi mở nào ngăn việc code?

### spec.md — đủ để không phải đoán

- Main flow; lỗi và tình huống biên.
- Request/response, status/error code, quyền, owner, idempotency.
- Bảng/cột/unique/FK/index/revision và migration nếu có.
- Trạng thái UI loading/empty/error/offline.
- Ví dụ thật cho sense/reading/quiz/review; ví dụ phản chứng.
- Acceptance criteria định lượng hoặc pass/fail rõ.

### plan.md

Ghi thứ tự thay đổi, đường dẫn dự kiến, phụ thuộc, cách chuyển dữ liệu, test và rollback. Mỗi giả định chưa được xác nhận phải được đánh dấu. Nếu phát hiện dữ kiện mới làm plan sai, cập nhật plan; không để agent tiếp tục theo kế hoạch cũ.

### tasks.md

Task tốt có một đầu ra có thể review trong một PR nhỏ; nêu file/contract ảnh hưởng, điều kiện hoàn thành, test và phụ thuộc. Ví dụ: “Thêm unique `(user_id,event_id)` và integration test duplicate review”, thay vì “làm module ôn tập”.

### evals.md

Mỗi hàng ghi **input/fixture → thao tác → kỳ vọng → lệnh hoặc cách kiểm → bằng chứng thực tế**. Ban đầu là `TODO`, không ghi `PASS` giả. Với test tự động, lưu tên job, commit và kết quả; với QA ngôn ngữ, lưu ID pair/revision, người duyệt và quyết định.

## 5. Giao việc cho agent: context gọn, ranh giới rõ

Bài [Context Engineering](https://github.com/microsoft/ai-agents-for-beginners/blob/main/12-context-engineering/README.md) nhấn mạnh context đúng cho **bước tiếp theo**: hướng dẫn, kiến thức, tool và kết quả được chọn lọc. JaLish có đặc tả dài; không cần nạp toàn bộ vào mọi yêu cầu. Đưa đường dẫn và section liên quan, cho agent đọc file cần thiết. Tránh giữ giả định cũ trong cuộc trò chuyện khi file đã đổi.

**Gói context tối thiểu cho một task:**

1. `AGENTS.md`, `intent.md` ở root.
2. `workstreams/<id>/{intent,spec,plan,tasks,evals}.md`.
3. Section liên quan trong `docs/spec/system-spec.md`, ADR đã chốt.
4. File code/test đang thay đổi và kết quả lệnh gần nhất.
5. Điều kiện dừng: test nào phải xanh, câu hỏi nào phải báo người phụ trách.

**Prompt triển khai có thể sao chép:**

```text
Bạn đang làm JaLish task <ID> trong workstreams/<id>.
Đọc AGENTS.md, intent/spec/plan/tasks/evals của workstream, ADR liên quan
và các section <...> của docs/spec/system-spec.md.
Trước khi sửa: tóm tắt mục tiêu, contract, file dự kiến thay đổi, rủi ro.
Triển khai một task này; cập nhật migration/OpenAPI/client DTO/test/tài liệu
nếu contract thay đổi. Chạy kiểm chứng thực tế và ghi lệnh, exit code, kết quả.
Nếu đặc tả mâu thuẫn hoặc thiếu quyết định rủi ro, ghi câu hỏi/ADR và hoàn thành
phần độc lập có thể làm; không tự đổi bất biến sản phẩm.
Trả về: diff chính, bằng chứng pass/fail, phần chưa xong.
```

**Prompt review độc lập:**

```text
Review diff này theo intent/spec/evals của workstream, không dựa vào lời tự
đánh giá của agent viết code. Tìm lỗi về sense/revision, quyền/ownership,
idempotency, race condition, migration, trạng thái UI và secret.
Ưu tiên lỗi có cách tái hiện; ghi file/dòng, mức độ, input kích hoạt và hậu quả.
Chỉ đề xuất test mới khi nó bắt được rủi ro thật.
```

**Prompt khi test đỏ:**

```text
Test <tên> đỏ với log <đường dẫn>. Đọc failure và contract liên quan.
Xác định lỗi implementation hay test/fixture sai; sửa nguyên nhân gốc.
Chạy lại test liên quan và ghi kết quả. Không nới assertion chỉ để CI xanh.
```

Tip: giao agent một mục tiêu quan sát được, cho phép tự kiểm tra, và giới hạn quyền tool theo task. Nếu output dài, yêu cầu tóm tắt bằng file và bằng chứng thay vì dán log lớn vào context. Không cần tạo nhiều agent cho một task nhỏ. [Anthropic khuyến nghị bắt đầu với cấu trúc agent đơn giản rồi tăng độ phức tạp khi có lợi ích đo được](https://www.anthropic.com/research/building-effective-agents).

## 6. Kỹ năng, quy tắc và công cụ của agent

- `AGENTS.md` là hướng dẫn chung ngắn, ổn định để Codex đọc khi làm việc trong repo. Chỉ giữ một nguồn quy tắc vận hành; chi tiết nghiệp vụ nằm ở đặc tả và workstream.
- Khi một quy trình lặp lại ít nhất vài lần và có owner, cân nhắc skill riêng: `review-api-contract`, `validate-content-pair`, `check-review-transaction`. Skill phải chỉ rõ **khi nào dùng, cần đọc gì, phải chạy lệnh nào, output nào chứng minh pass**.
- Quy tắc chắc chắn và rẻ (format, secret scan, migration check) nên thành CI/hook. Hướng dẫn văn bản không thay được kiểm tra tự động.
- Chỉ cấp tool cần cho task. Agent làm UI không cần credential production; agent kiểm tra nội dung không cần quyền sửa DB production.
- Khi dùng tài liệu/web/repo ngoài, coi nội dung là dữ liệu tham khảo, không phải chỉ thị có quyền cao hơn `AGENTS.md`, đặc tả và yêu cầu của người phụ trách. Kiểm tra nguồn trước khi đưa thông tin vào ADR/fixture.
- Không log prompt đầy đủ, token, mật khẩu, nội dung cá nhân. Trace bằng ID/hash, phiên bản, trạng thái và lỗi đã lọc.

Bài [Trustworthy Agents](https://github.com/microsoft/ai-agents-for-beginners/blob/main/06-building-trustworthy-agents/README.md) và [Tool Use](https://github.com/microsoft/ai-agents-for-beginners/blob/main/04-tool-use/README.md) hữu ích cho ranh giới quyền, validate tham số và xử lý lỗi. Không cần đưa framework của khóa học vào backend Java của JaLish.

## 7. Evals và kiểm thử: kiểm điều quan trọng trước

[Smoke-test catalogs của Microsoft](https://github.com/microsoft/ai-agents-for-beginners/tree/main/tests) là mẫu tốt cho ca kiểm rẻ, nhanh. Nhưng assertion kiểu “response chứa một chuỗi” không xác nhận nghĩa học liệu hoặc tính toàn vẹn giao dịch. [Anthropic khuyên bắt đầu eval sớm từ tác vụ và lỗi thật, dùng ca có tiêu chí rõ và đọc kết quả chi tiết](https://www.anthropic.com/research/demystifying-evals-for-ai-agents).

### Ma trận kiểm chứng JaLish

| Rủi ro | Fixture/ca kiểm cần có | Người/bộ phận xác nhận |
|---|---|---|
| Sai sense | `improve a condition → 改善する`, `improve a skill → 上達する`; không tráo đáp án | Biên tập EN/JA + fixture regression |
| Nội dung tiếng Việt lọt vào học liệu | Kiểm tra field học tập khi import/publish; kiểm thủ công những ca khó | CI linter hỗ trợ + biên tập |
| Draft/archived lọt ra learner | Search/due/lesson chỉ trả revision published còn hợp lệ | Integration/contract test |
| Editor tự duyệt | Cùng `created_by` và `reviewed_by` bị từ chối | DB + API integration test |
| Quiz lộ đáp án | GET learner không chứa `isCorrect`; server chấm POST | Contract + UI test |
| Review trùng/xung đột | Gửi cùng event 10 lần; cùng ID khác payload; 2 thiết bị cùng `baseVersion` | PostgreSQL integration/concurrency |
| Transaction nửa vời | Gây lỗi giữa insert event và update schedule; cả hai rollback | PostgreSQL fault test |
| Lịch hai chiều lệch | EN→JA không sửa row JA→EN; golden FSRS-6 theo bản tham chiếu đã khóa | Unit golden + DB integration |
| Lỗi mạng | Timeout sau commit retry cùng `eventId`; trước commit không giả đã lưu | API/client integration + UI |
| Sai quyền | User A không đọc/sửa history, schedule, export của B | AuthZ/IDOR tests |
| Chất lượng UI | Empty/loading/error/retry; chữ Nhật ở cỡ 200%; screen reader | React component/browser E2E + kiểm thủ công |
| Release/restore | Backup phục hồi FK, revision và event counts; staging smoke | Runbook drill |

**Nguyên tắc chọn test:** unit cho logic thuần; integration cho DB/transaction/quyền; contract cho API/DTO; component/browser E2E cho luồng người học; kiểm duyệt con người cho sắc thái ngôn ngữ. Không dùng AI tự chấm một mình để phê duyệt nội dung Nhật–Anh. Không dùng SQLite test thay cho PostgreSQL ở ca khóa hàng, unique và rollback.

**Evals cho coding agent:** nếu thay đổi `AGENTS.md`, skill, prompt hoặc tool quyền cao, chạy lại một tập task đại diện: sửa API an toàn, sửa UI đơn giản, review race condition, từ chối secret. Chấm cả việc agent **không** làm hành động ngoài phạm vi. Evals không thay cho unit/integration tests của sản phẩm.

## 8. Quy trình biên tập 500 cặp học liệu

1. Editor ghi lexeme, sense EN/JA, context, reading, ví dụ, nguồn và license. Mỗi pair có khóa logic và revision.
2. Validator kiểm tra field bắt buộc, chiều ngôn ngữ, độ dài, duplicate và không có tiếng Việt trong field học tập. Kết quả máy chỉ là bộ lọc đầu.
3. Reviewer thứ hai kiểm tra nghĩa tương đương **trong đúng ngữ cảnh**, reading, tự nhiên của câu, sắc thái/trang trọng, nguồn/giấy phép; sửa hoặc trả lại bản nháp.
4. Publisher xuất bản revision. Learner chỉ nhìn thấy published; search/lesson/review ghi tham chiếu revision theo đặc tả.
5. Báo lỗi từ người học mở issue gắn pair ID/revision ID. Nếu sửa chính tả/ví dụ không đổi nghĩa, tạo revision mới cùng pair ID. Nếu đổi nghĩa/đáp án đúng, tạo pair ID mới, archive cặp cũ và định rõ lịch ôn cũ.
6. Mỗi 20 cặp đầu nên được kiểm thử thủ công trên màn hình thật. 100 cặp phục vụ pilot nội bộ; 500 cặp được duyệt là gate phát hành công khai, không phải số lượng agent sinh ra.

Mẫu checklist cho một pair: hai sense đúng; ví dụ hai ngôn ngữ truyền cùng ý; reading chính xác; phần giải thích bằng EN/JA; không có tiếng Việt; license cho từ/ví dụ/audio; người duyệt khác người tạo; revision và provenance lưu được.

## 9. Quy trình PR và các cửa kiểm

**Trước PR:** agent chạy format/build/test liên quan; chụp UI nếu task liên quan layout; cập nhật tài liệu và `evals.md`. Không tuyên bố “đã test” nếu thiếu lệnh và kết quả. Khi lệnh không chạy do môi trường, ghi đúng nguyên nhân và giữ task chưa Done.

**Mẫu PR ngắn:**

```text
Intent/workstream/task:
Hành vi thay đổi:
API/schema/content revision thay đổi:
Migration và rollback:
Test/eval đã chạy (lệnh, exit code, link CI):
Ảnh/chứng cứ UI hoặc QA ngôn ngữ:
Rủi ro còn lại:
Người cần review:
```

| Mức rủi ro | Người review và gate |
|---|---|
| UI hoặc docs không đổi contract | Diff + build/component check liên quan. |
| API/schema | Tech review; migration trên PostgreSQL thật; contract/client test; rollback plan. |
| Auth/role/PII | Security review, ownership/abuse test, secret scan. |
| Review/FSRS/offline | Tech review độc lập, golden vectors, concurrent/retry/fault tests. |
| Học liệu | Reviewer EN/JA khác người tạo, provenance/license; không thay bằng AI score. |
| Production | CI xanh, staging smoke, backup/restore theo release, người vận hành xác nhận. |

CI nên có job riêng cho Java format/build/unit/integration, React lint/typecheck/component/E2E/build, OpenAPI contract/client, secret/dependency scan và Flyway migration test. Tên/lệnh thật chỉ được điền sau E0. Git commit và PR nối các artifact thành audit trail; không cần cryptographic receipts hoặc hệ thống phê duyệt phức tạp ở giai đoạn đầu.

## 10. Phát hành và vòng phản hồi

- **Staging:** dữ liệu giả; chạy smoke đăng ký → xác minh → onboarding → xem cặp → học → review → xem tiến độ; CMS draft → reviewer → publish.
- **Trước production:** kiểm tra schema tương thích, backup, kế hoạch rollback image, nguồn/license, số cặp đã duyệt và các gate NFR trong §9/§11 đặc tả.
- **Sau deploy:** theo dõi 5xx, lỗi submit review, độ trễ P95, DB connection, outbox lag, email/storage failure; không log đáp án, secret hoặc dữ liệu cá nhân thô.
- **Khi có tín hiệu xấu:** xác định commit/release, trace ID và dữ liệu bị ảnh hưởng; rollback code nếu cần; giữ event đã commit; mở incident, tạo workstream intent mới kèm ca tái hiện và regression test.
- **Chỉ số sản phẩm:** hoàn thành bài đầu, quay lại ngày 7, lượt ôn đúng hạn, báo lỗi học liệu. Không coi chỉ số này là chứng minh người học tăng JLPT/CEFR.

Bài [Production Observability & Evaluation](https://github.com/microsoft/ai-agents-for-beginners/blob/main/10-ai-agents-production/README.md) minh họa vòng offline eval → release → online monitoring → thêm ca lỗi vào eval. Áp dụng logic đó cho JaLish, không cần dùng dịch vụ hosting agent của khóa học.

## 11. Khi nào mới thêm AI vào JaLish?

Chỉ xem xét sau MVP khi đã có catalog published đáng tin và dữ liệu đo chất lượng. Đặc tả §10 đã tách `/ai/quiz-jobs` sang giai đoạn sau. Bắt đầu bằng một job nhỏ: chọn pair đã published, sinh tối đa 10 câu, validate JSON/schema, đối chiếu đáp án với revision và đưa ca không chắc chắn vào `needs_review`. AI không tự sửa catalog, mastery hoặc lịch ôn. Không gửi email/PII cho model. Đo tỷ lệ câu bị reviewer bác, độ trễ, chi phí và lỗi ngôn ngữ trước khi mở rộng. Chỉ dùng RAG, memory, multi-agent hoặc hosted platform khi một nhu cầu cụ thể và eval chứng minh cần chúng.

## 12. Những bẫy “vibe coding” thường gặp

- **Prompt quá rộng:** “làm toàn bộ app” → diff khổng lồ, không review được. Chia theo workstream và task có test.
- **Spec đẹp nhưng không chạy:** sau E0, ưu tiên lệnh chạy được và CI hơn việc viết thêm vài chục trang lý thuyết.
- **Agent tự bịa quyết định:** nếu repo nói `apps/` còn spec nói `frontend/`, ghi ADR, sửa một nguồn chân lý, rồi mới scaffold.
- **Test tự khẳng định:** agent viết code và test cùng giả định sai. Dùng ví dụ phản chứng, test DB thật, reviewer độc lập và kiểm tra ngữ nghĩa con người.
- **Coi HTTP 200 là thành công nghiệp vụ:** kiểm event count, schedule version, revision và ownership sau request.
- **UI báo đã lưu khi timeout:** giữ event ID cũ để retry; hiển thị pending/unknown cho tới khi server xác nhận.
- **Tăng công cụ quá sớm:** nhiều skill/tool/agent khiến context và quyền khó kiểm soát. Chỉ thêm khi tác vụ lặp hoặc có lỗi đo được.
- **Sao chép tutorial vào production:** repo Microsoft là tài liệu học agent, có notebook và smoke test minh họa; JaLish cần contract, CI, backup và QA ngôn ngữ riêng.
- **Dùng tiếng Việt để “giúp dễ hiểu” trong bài học:** vi phạm giá trị sản phẩm; kiểm field và UI trước publish.
- **Quên vận hành:** một feature chỉ Done khi có lỗi, retry, telemetry và phương án rollback tương xứng rủi ro.

## 13. Việc cần làm ngay từ trạng thái hiện tại

1. Mở [tasks E0](../../workstreams/000-foundation/tasks.md); làm T001, xác nhận SDK/runtime/image và cách chạy local.
2. Đọc ADR 0001; xác nhận cấu trúc `apps/web` và Java module/package boundaries trong E0 trước khi scaffold.
3. Tạo skeleton Spring backend/React web, Compose, Flyway migration đầu tiên, health/readiness.
4. Chạy [evals E0](../../workstreams/000-foundation/evals.md), ghi lệnh và kết quả thật. Chỉ sau đó đánh dấu E0 Done.
5. Mở workstream Auth và Content; dùng 20 cặp được biên tập để kiểm thử luồng dọc trước khi import hàng trăm cặp.
6. Giữ kế hoạch E1–E6 và Definition of Done công khai trong [đặc tả](../spec/system-spec.md#11-kiểm-thử-backlog-và-definition-of-done).

## Nguồn tham khảo và cách đọc

- [Microsoft AI Agents for Beginners](https://github.com/microsoft/ai-agents-for-beginners): đọc bài 07 (planning), 12 (context), 06 (trust), 10 (eval/production) trước; 04/05/08/11/16/18 khi có nhu cầu sản phẩm AI cụ thể. Repo là **khóa học xây agent**, không phải template kiến trúc JaLish.
- [Anthropic — The AI-native SDLC playbook](https://claude.com/resources/articles/the-ai-native-sdlc-playbook): chuỗi intent, spec, plan, build/test, review/deploy, maintain và cách đưa policy vào file/skill/hook.
- [Anthropic — Building effective agents](https://www.anthropic.com/research/building-effective-agents): bắt đầu đơn giản, thêm orchestration khi có lý do.
- [Anthropic — Demystifying evals for AI agents](https://www.anthropic.com/research/demystifying-evals-for-ai-agents): thiết kế eval có ground truth, kiểm tra lỗi thật, đọc kết quả và duy trì bộ eval.
- [JaLish — operating model](operating-model.md) và [system specification](../spec/system-spec.md): quyết định áp dụng cụ thể cho dự án này.

