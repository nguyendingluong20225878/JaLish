# Đặc tả kỹ thuật hệ thống JaLish

> Baseline nhập từ [bản đặc tả đã soạn](https://chatgpt.com/space/page_ab9af5233fd881919aa9f1d42457bdc9), ngày 17/11/2026. Chỉ đổi tên sản phẩm; các quyết định kỹ thuật cần được kiểm chứng bằng ADR và bài kiểm thử khi triển khai.

Ứng dụng dành cho người Việt đã có nền tảng ít nhất một trong hai ngôn ngữ Nhật hoặc Anh, học ngôn ngữ còn lại trực tiếp qua ngôn ngữ đã biết, nghĩa trong ngữ cảnh, bài học theo kỹ năng và ôn tập hai chiều. Tài liệu này là baseline triển khai: khi phát hiện một quyết định chưa đủ thông tin, đội phát triển tạo ADR và cập nhật contract trước khi viết code phụ thuộc vào quyết định đó. Phiên bản đặc tả: 1.1, ngày 18/11/2026. [Đặc tả sản phẩm và chương trình học](product-learning-spec.md) bổ sung phạm vi curriculum, dữ liệu, kiểm tra, voice và AI. Các contract lesson/MCQ ở đây là baseline kỹ thuật cho lát cắt đầu tiên; mở rộng schema/API theo đặc tả chương trình trước khi code hoạt động mới.

# 1. Phạm vi và quyết định sản phẩm

**Nguyên tắc bất biến:** không có bản dịch tiếng Việt, gợi ý tiếng Việt hay đáp án tiếng Việt trong thẻ, câu ví dụ, bài tập, giải thích học thuật và phản hồi AI. Tiếng Việt được phép trong đăng nhập, trợ giúp tài khoản, cài đặt và thông báo vận hành. Nội dung học xuất bản phải có tiếng Anh và tiếng Nhật đã được người biên tập kiểm tra.

**Người dùng mục tiêu:** người Việt có nền tảng ít nhất một trong tiếng Anh hoặc tiếng Nhật, chọn ngôn ngữ nền và ngôn ngữ đích. CEFR A2→C1 và N5→N1 là trục trình độ tương ứng, tự khai báo, độc lập; không đòi người mới phải đạt cả A2 và N5, không coi tự khai báo là chứng chỉ. Onboarding/validation ở §5 và §12 cần sửa theo quyết định này trước khi triển khai Auth/Client.

| Giai đoạn | Bắt buộc | Chưa thuộc giai đoạn |
|---|---|---|
| MVP công khai | Email/password và xác minh email; chọn hướng học; Japanese through English với 500 cặp nghĩa đã duyệt và các unit N5 đã công bố; từ/ngữ pháp/đọc/nghe, audio + transcript cho bài nghe; kiểm tra unit; tìm kiếm; thẻ hai chiều/FSRS; tiến độ theo kỹ năng; CMS; backup và giám sát | Google login, ghi âm/chấm phát âm, phòng nói AI, trả phí, cộng đồng, đề thi thử full level |
| Sau MVP | Phủ đủ N5 rồi N4→N1 theo gate nội dung; English through Japanese theo CEFR; thi thử; ghi âm/phát lại; AI tutor và phòng mô phỏng nói khi đạt gate; Google login; đồng bộ lượt ôn offline; công cụ biên tập hàng loạt | Thanh toán và mạng xã hội, trừ khi có yêu cầu sản phẩm mới |

P1/P2 chạy web responsive/PWA cho Learner; CMS là nhóm route React được bảo vệ cho Editor/Publisher/Admin. Native Android/iOS là quyết định sau P2; PWA có thể cài trên một số trình duyệt nhưng không được quảng bá là app native. Bản dùng thử nội bộ có thể bắt đầu với 100 cặp đã duyệt, nhưng không gọi là MVP công khai cho tới khi đạt 500 cặp và toàn bộ acceptance gate. Một “cặp” là hai nghĩa cụ thể trong một ngữ cảnh, không phải hai chuỗi từ đơn.

**Chỉ số sản phẩm để đo sau phát hành:** tỷ lệ hoàn thành bài đầu tiên, tỷ lệ quay lại ngày 7, số lượt ôn đúng hạn, tỷ lệ báo lỗi nội dung. Đây là chỉ số quan sát, không phải lời hứa hiệu quả học tập.

# 2. Context, kiến trúc và công nghệ

| Actor | Quyền chính |
|---|---|
| Learner | Đọc nội dung đã xuất bản, học và quản lý dữ liệu của chính mình |
| Editor | Tạo/sửa bản nháp, gửi duyệt |
| Publisher | Duyệt, trả lại, xuất bản và thu hồi nội dung; không duyệt bản do chính mình tạo |
| Admin | Quản lý tài khoản, role và cấu hình; mọi thay đổi có audit log |
| Worker | Gửi email, tạo projection tiến độ, xử lý tác vụ nền; không có quyền HTTP của người dùng |
| Email/Object Storage | Dịch vụ ngoài qua adapter, có timeout và retry hữu hạn |

**Stack đã chốt:** Java Spring Boot backend, ReactJS frontend web responsive/PWA, PostgreSQL và Docker theo [ADR 0001](../adr/0001-stack-and-platform.md). TypeScript là lựa chọn triển khai trong React; version runtime/library và công cụ build được khóa ở E0.

**Kiến trúc:** modular monolith. React gọi REST API Spring Boot qua HTTPS; API thực thi Auth, Content, Learning, Review, Progress và CMS trên PostgreSQL. Worker cùng codebase xử lý outbox. Không có microservice, Redis, vector database hoặc message broker trong MVP. Audio nằm trong object storage private hoặc CDN public chỉ đối với tài nguyên đã xuất bản. Cache HTTP có ETag cho học liệu công khai; lịch ôn và dữ liệu cá nhân đọc từ database. Sơ đồ phụ thuộc: API → Application → Domain; Infrastructure → Application/Domain; Domain không phụ thuộc Spring Web, JPA hoặc provider.

| Lớp | Quyết định |
|---|---|
| Learner/CMS | Một ReactJS web app (TypeScript), responsive, route learner/admin, component và state theo feature; lockfile npm. PWA manifest + service worker cho app shell và cache học liệu được phép; IndexedDB chỉ xem xét cho event queue sau MVP |
| API | Java Spring Boot, Spring Web, Bean Validation, Spring Data JPA/Hibernate, PostgreSQL driver, OpenAPI; khóa phiên bản tương thích tại E0 |
| Auth | Spring Security với password encoder chuẩn, user UUID, JWT access và refresh session tự quản lý có rotation; cookie/CSRF cho browser |
| DB | PostgreSQL, migration Flyway; khóa image version ở E0; tất cả thời điểm UTC dạng `timestamptz` |
| Local | Docker Compose gồm React web, Spring API, worker, PostgreSQL và Mailpit; object storage giả lập qua thư mục local hoặc MinIO nếu cần kiểm thử upload |
| Production | React static assets qua reverse proxy/CDN; một EC2 chạy Spring API/worker bằng Docker Compose giai đoạn đầu; managed PostgreSQL, S3, TLS, secret manager; ECS chỉ xem xét sau khi đo tải |
| Telemetry | OpenTelemetry trace/metric, log JSON có correlation ID; cảnh báo qua dịch vụ vận hành hiện có |

**Cấu trúc mã nguồn:** `backend/` chứa Java modules/packages `api`, `application`, `domain`, `infrastructure`, `worker` và tests; `apps/web/src/features/{auth,onboarding,content,lessons,review,progress,admin}` chứa React component, hooks, API client và types theo feature. E0 chốt Maven multi-module hay package boundaries qua dependency test. Module chỉ giao tiếp qua application contract; không truy vấn bảng sở hữu module khác bằng repository tùy tiện.

Chi tiết tính năng và provenance được ghi trong [báo cáo đối chiếu repo](../research/reference-repos-audit.md); không nhập học liệu từ repo tham khảo khi chưa rõ quyền. Các repo tham khảo xác nhận lựa chọn pattern: [Nihongo Sekai](https://github.com/LuongFu/SWRT_D11-RT01_Nihongo_Sekai) cho cấu trúc khóa học/tiến độ và phân quyền; [AppHocTiengNhat](https://github.com/nguyenkyanh2003/AppHocTIengNhat) cho vòng học bài → luyện tập → ôn thẻ; [Oboe](https://github.com/OboeProjectTeam/OboeProject) cho CMS và cách tách frontend/backend. Không sao chép MongoDB, diễn đàn, thanh toán hay WebSocket từ các repo này. Đặc biệt, cache đọc offline trong AppHocTiengNhat không được coi là bằng chứng cho cơ chế ghi lượt ôn offline.

# 3. Từ điển dữ liệu và ranh giới nghĩa

**Khái niệm:** `concept` là nhóm ý nghĩa để quản trị; `lexeme` là dạng từ hiển thị; `sense` là một nghĩa cụ thể; `learning_pair` nối đúng một sense tiếng Anh với một sense tiếng Nhật trong một ngữ cảnh; `pair_revision` là phiên bản nội dung bất biến đã xuất bản. Một lexeme có nhiều sense, nhiều reading; một sense thuộc nhiều concept nếu cần. Không suy diễn mọi từ cùng concept là từ thay thế được.

Ví dụ: `improve` có sense “improve a condition” ghép với `改善する` trong ngữ cảnh sửa tình trạng; sense “improve a skill” ghép với `上達する` trong ngữ cảnh năng lực. `彼` không tự động là đáp án hợp lệ của mọi câu có `he`: cặp phải có ngữ cảnh và người duyệt xác nhận.

| Bảng | Cột bắt buộc và quan hệ | Ràng buộc/index trọng yếu |
|---|---|---|
| `app_users` | UUID user ID, normalized_email, email_confirmed, created_at, disabled_at | unique normalized_email; không xóa cứng khi còn lịch sử |
| `user_profiles` | user_id PK/FK, known_language, target_language, english_level nullable, japanese_level nullable, timezone, daily_goal_minutes, onboarding_completed_at | CHECK known/target khác nhau và thuộc en/ja; trình độ chưa biết lưu SQL NULL; goal 5–120 phút; timezone IANA |
| `refresh_sessions` | id, user_id, family_id, token_hash, issued_at, expires_at, consumed_at, revoked_at, device_label | unique token_hash; index user_id/family_id |
| `account_tokens` | id, user_id, purpose, token_hash, expires_at, consumed_at | unique token_hash; purpose verification/reset; dùng một lần |
| `concepts` | id, slug, definition_en | unique slug |
| `lexemes` | id, language_code, lemma, normalized_lemma, part_of_speech | CHECK language_code IN ('en','ja'); index language_code/normalized_lemma |
| `lexeme_readings` | id, lexeme_id, reading, script, is_primary | unique lexeme_id/reading; tối đa một primary bằng partial unique index |
| `senses` | id, lexeme_id, definition_en, usage_note_en, register | index lexeme_id |
| `concept_senses` | concept_id, sense_id | composite PK; 2 FK |
| `learning_pairs` | id, logical_key, current_revision_id, archived_at | unique logical_key; ID giữ nguyên khi sửa chính tả |
| `pair_revisions` | id, pair_id, revision_no, en_sense_id, ja_sense_id, display_en, display_ja, readings_ja, definition_en, usage_note_en, context_en, context_ja, source_url, license_code, status, created_by, reviewed_by, published_at | immutable snapshot sau publish; unique pair_id/revision_no; FK và kiểm tra language |
| `example_pairs` | id, pair_revision_id, english_sentence, japanese_sentence, japanese_reading, note_en | FK pair_revision; mỗi cặp xuất bản cần ít nhất một ví dụ |
| `lessons` | id, slug, current_revision_id | unique slug |
| `lesson_revisions` | id, lesson_id, revision_no, title_en, objective_en, level_en, level_ja, status, created_by, reviewed_by | unique lesson_id/revision_no |
| `lesson_items` | lesson_revision_id, position, pair_revision_id, section | composite PK lesson_revision_id/position |
| `questions` | id, lesson_revision_id, type, prompt_en_or_ja, explanation_en_or_ja, pair_revision_id | index lesson_revision_id |
| `question_options` | id, question_id, label, is_correct, position | unique question_id/position; đúng một option correct khi publish; immutable sau publish; chỉ server đọc is_correct |
| `lesson_progress` | user_id, lesson_id, last_revision_id, state, checkpoint_position, completed_at, version | PK user_id/lesson_id |
| `exercise_attempts` | id, user_id, lesson_revision_id, submitted_at, score, total, idempotency_key | unique user_id/idempotency_key |
| `exercise_answers` | attempt_id, question_id, selected_option_id, is_correct | PK attempt_id/question_id |
| `user_favorites` | user_id, pair_id, created_at | PK user_id/pair_id |
| `review_schedules` | user_id, pair_id, direction, state, due_at, stability, difficulty, last_reviewed_at, repetitions, lapses, version, scheduler_version | PK user_id/pair_id/direction; index user_id/direction/due_at |
| `review_events` | id, user_id, event_id, pair_id, direction, base_version, rating, response_time_ms, pair_revision_id, received_at, result_due_at, scheduler_version, request_hash | unique user_id/event_id; index user_id/received_at |
| `activity_events` | id, user_id, type, source_id, happened_at, timezone_at_event, local_date | unique user_id/type/source_id; local_date cố định để tính streak |
| `learning_sessions` | id, user_id, mode, started_at, last_heartbeat_at, last_sequence, active_seconds, ended_at | index user_id/started_at; active_seconds tăng tối đa 30 mỗi heartbeat |
| `outbox_messages` | id, type, payload, available_at, attempts, processed_at | index available_at WHERE processed_at IS NULL |
| `media_assets` | id, pair_revision_id, language_code, storage_key, mime_type, license_code, published_at | FK revision; unique storage_key; không public trước publish |
| `account_deletion_requests` | id, user_id, requested_at, purge_after, status | unique active request/user; worker xử lý |
| `account_export_jobs` | id, user_id, status, storage_key, expires_at | FK user; kết quả tải bằng URL ngắn hạn |
| `admin_audit_logs` | id, actor_id, action, target_type, target_id, before_hash, after_hash, occurred_at | append-only; không chứa secret |

**Quy tắc version:** bản nháp có thể sửa; khi publish, revision bất biến. Sửa chính tả hoặc ví dụ tạo revision mới cùng pair ID để giữ schedule; đổi nghĩa hoặc đáp án đúng tạo pair ID mới, archive cặp cũ, không tự chuyển lịch ôn. Display, reading và giải thích được snapshot trong pair revision; không sửa sense/lexeme đã được revision published tham chiếu nếu thay đổi đó ảnh hưởng ngữ nghĩa hiển thị. Review event lưu revision đã được người học xem. Nếu nội dung bị thu hồi vì sai nghiêm trọng, due query loại cặp đó và trả danh sách card bị thu hồi cho client khi đồng bộ.

# 4. DDL cốt lõi và bất biến giao dịch

Migration đầu tiên phải tạo FK thật, CHECK, unique và index; không để các khóa chỉ được kiểm tra bằng code. Mẫu dưới đây là schema tối thiểu cho phần rủi ro cao. Các bảng còn lại theo data dictionary ở §3, có migration và kiểm thử tích hợp riêng.

```sql
CREATE TYPE learning_direction AS ENUM ('en_to_ja','ja_to_en');
CREATE TYPE content_status AS ENUM ('draft','in_review','approved','published','archived');

CREATE TABLE lexemes (
  id uuid PRIMARY KEY,
  language_code text NOT NULL CHECK (language_code IN ('en','ja')),
  lemma text NOT NULL,
  normalized_lemma text NOT NULL,
  part_of_speech text NOT NULL
);
CREATE INDEX ix_lexemes_search ON lexemes(language_code, normalized_lemma);

CREATE TABLE senses (
  id uuid PRIMARY KEY,
  lexeme_id uuid NOT NULL REFERENCES lexemes(id),
  definition_en text NOT NULL,
  usage_note_en text,
  register text
);
CREATE TABLE learning_pairs (
  id uuid PRIMARY KEY,
  logical_key text NOT NULL UNIQUE,
  current_revision_id uuid,
  archived_at timestamptz
);
CREATE TABLE pair_revisions (
  id uuid PRIMARY KEY,
  pair_id uuid NOT NULL REFERENCES learning_pairs(id),
  revision_no integer NOT NULL CHECK (revision_no > 0),
  en_sense_id uuid NOT NULL REFERENCES senses(id),
  ja_sense_id uuid NOT NULL REFERENCES senses(id),
  display_en text NOT NULL,
  display_ja text NOT NULL,
  readings_ja jsonb NOT NULL CHECK (jsonb_typeof(readings_ja) = 'array'),
  definition_en text NOT NULL,
  usage_note_en text NOT NULL,
  source_url text NOT NULL,
  license_code text NOT NULL,
  context_en text NOT NULL,
  context_ja text NOT NULL,
  status content_status NOT NULL DEFAULT 'draft',
  created_by uuid NOT NULL REFERENCES app_users(id),
  reviewed_by uuid REFERENCES app_users(id),
  published_at timestamptz,
  UNIQUE(pair_id, revision_no),
  CHECK (created_by IS DISTINCT FROM reviewed_by)
);
ALTER TABLE learning_pairs ADD CONSTRAINT fk_current_revision
  FOREIGN KEY (current_revision_id) REFERENCES pair_revisions(id);
CREATE INDEX ix_pair_revisions_pair ON pair_revisions(pair_id, revision_no DESC);

CREATE TABLE review_schedules (
  user_id uuid NOT NULL REFERENCES app_users(id),
  pair_id uuid NOT NULL REFERENCES learning_pairs(id),
  direction learning_direction NOT NULL,
  state text NOT NULL CHECK (state IN ('new','learning','review','relearning')),
  due_at timestamptz NOT NULL,
  stability double precision,
  difficulty double precision,
  last_reviewed_at timestamptz,
  repetitions integer NOT NULL DEFAULT 0 CHECK (repetitions >= 0),
  lapses integer NOT NULL DEFAULT 0 CHECK (lapses >= 0),
  version bigint NOT NULL DEFAULT 0,
  scheduler_version text NOT NULL,
  PRIMARY KEY(user_id, pair_id, direction)
);
CREATE INDEX ix_review_due ON review_schedules(user_id, direction, due_at);

CREATE TABLE review_events (
  id uuid PRIMARY KEY,
  user_id uuid NOT NULL REFERENCES app_users(id),
  event_id uuid NOT NULL,
  pair_id uuid NOT NULL REFERENCES learning_pairs(id),
  direction learning_direction NOT NULL,
  base_version bigint NOT NULL,
  rating smallint NOT NULL CHECK (rating BETWEEN 1 AND 4),
  pair_revision_id uuid NOT NULL REFERENCES pair_revisions(id),
  response_time_ms integer CHECK (response_time_ms BETWEEN 0 AND 600000),
  received_at timestamptz NOT NULL,
  result_due_at timestamptz NOT NULL,
  scheduler_version text NOT NULL,
  request_hash bytea NOT NULL,
  FOREIGN KEY (user_id,pair_id,direction) REFERENCES review_schedules(user_id,pair_id,direction),
  UNIQUE(user_id,event_id)
);
```

Dùng constraint trigger hoặc service + integration test để bảo đảm `en_sense_id` trỏ lexeme `en`, `ja_sense_id` trỏ `ja`, và `current_revision_id` thuộc cùng `pair_id` ở trạng thái `published`. Dùng deferred constraint trigger cho các điều kiện “ít nhất một ví dụ/cặp” tại thời điểm publish. Không dùng `ON DELETE CASCADE` cho content đã xuất bản, schedule hoặc event. Thay xóa bằng archive; xóa dữ liệu người dùng theo quy trình riêng và thời hạn lưu trữ đã công bố.

**Search:** normalize bằng Unicode NFC và case folding cho tiếng Anh; không chuyển Kanji thành một chuỗi Latin duy nhất. Có cột đọc kana và có thể thêm romaji được biên tập; tạo index riêng cho lemma và reading. MVP dùng prefix search có phân trang; fuzzy/semantic search là phần mở rộng sau phép đo. Không lấy toàn bộ từ điển rồi lọc trên client.

**Mastery:** nguồn chân lý là review events và schedules theo `pair_id + direction`. Dashboard gọi “đã xem” nếu có activity học, “đang ôn” nếu có schedule; “thành thạo” khi schedule ở `review`, stability ≥ 21 ngày và có ít nhất hai rating ≥ 3 ở chiều đó. Đây là chỉ số sản phẩm, không phải chứng nhận năng lực JLPT/CEFR.

# 5. Luồng nghiệp vụ và trạng thái

## UC 01 Đăng ký và onboarding

Client gửi email/password; API chuẩn hóa email, validate password tối thiểu 12 ký tự. Nếu email chưa tồn tại, API tạo user và profile trong một transaction, tạo token xác minh một lần có hạn 24 giờ và outbox email. Response `202 pending_verification` có dạng chung cả khi email đã tồn tại theo ADR 0004, không trả userId. Worker gửi email và retry tối đa 5 lần với backoff; lỗi email không rollback user. Link xác minh mang token thô; DB chỉ giữ hash, outbox giữ ciphertext bằng khóa ngoài DB. Dùng lại token đã xác minh trả kết quả đã xác minh, token hết hạn trả `TOKEN_EXPIRED` và có resend giới hạn. Chỉ user đã xác minh được lấy access token học. Sau xác minh, user chọn `known_language` và `target_language` khác nhau (`en`/`ja`), tự khai báo trình độ đã có của mỗi ngôn ngữ (trình độ chưa biết gửi JSON `null` và lưu SQL NULL), timezone IANA và mục tiêu 5–120 phút/ngày; lưu profile và `onboarding_completed_at`. API/profile migration phải được mở rộng trước khi triển khai onboarding. Không có placement test trong MVP; hệ thống không tự nâng cấp trình độ từ vài câu trả lời.

## UC 02 Tìm kiếm và học cặp nghĩa

Precondition: nội dung published. Search theo ngôn ngữ nguồn, thuật ngữ, trình độ và cursor; trả các sense được phân nhóm theo lexeme, từng learning pair có context, usage note, reading, ví dụ và revision. Chỉ hiển thị cặp có revision published. Khi người học ấn “đã học”, client gửi `activityEventId`; server unique theo event ID, tạo activity và tạo hai schedule trạng thái `new` nếu chưa có. Retry trả cùng kết quả, không tăng tiến độ. Nếu một cặp bị thu hồi giữa lúc xem và ghi nhận, trả `CONTENT_RETIRED`; client bỏ nội dung cache đó sau khi đồng bộ.

## UC 03 Hoàn thành bài học

`POST /lessons/{id}/start` upsert `lesson_progress` với `last_revision_id` và version; trả snapshot revision cùng câu hỏi không chứa đáp án. Checkpoint dùng `PUT /lessons/{id}/checkpoint` với `If-Match` version, chỉ chấp nhận position kế tiếp trong lesson revision để ghi nhận đã xem tuần tự; version cũ trả `409 STALE_PROGRESS` và trạng thái mới. Nộp bài có `attemptId` UUID; transaction kiểm tra quyền, bài và câu hỏi thuộc revision đã bắt đầu, chấm theo đáp án server, ghi attempt/answers, cập nhật lesson progress và activity, tạo schedule cho cặp trong bài bằng `INSERT ... ON CONFLICT DO NOTHING`. Cùng attemptId/cùng payload trả kết quả cũ; payload khác trả `409 IDEMPOTENCY_KEY_REUSED`. Điểm đạt ≥ 70% và checkpoint đã tới section cuối thì `completed`; dưới ngưỡng giữ `in_progress`, cho làm lại và lưu mọi attempt. Không xóa attempt cũ khi học lại.

## UC 04 Ôn thẻ hai chiều

`GET /reviews/due` trả tối đa 20 card, ưu tiên due_at tăng dần, có `pairId`, `pairRevisionId`, `direction`, `scheduleVersion`, `dueAt`, mặt trước/mặt sau và ngữ cảnh. Mặt sau được API gửi trong payload nhưng client chỉ hiển thị sau khi người dùng bấm reveal; đây là học tự đánh giá, không tuyên bố chống gian lận. Chỉ cho đánh giá sau reveal. Rating 1 Again, 2 Hard, 3 Good, 4 Easy; không cho client gửi `nextDueAt`.

Khi submit, server mở transaction, tìm `eventId` cũ. Cùng request hash trả response cũ; hash khác trả 409. Khóa schedule bằng `SELECT ... FOR UPDATE`, kiểm tra ownership, pair chưa archive, revision hiện tại hoặc revision cũ còn hợp lệ, và `baseVersion` bằng version hiện hành. Nếu mismatch, trả `409 STALE_REVIEW` cùng phiên bản mới, không ghi review đã áp dụng. Nếu hợp lệ, chạy scheduler bằng thời gian server, ghi review event, cập nhật schedule/version và activity trong cùng transaction; commit xong mới trả 200. Lỗi database rollback toàn bộ. Hai chiều có hàng riêng, vì vậy nộp EN→JA không thay JA→EN.

**Scheduler:** dùng FSRS-6 với 21 tham số mặc định `[0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542]` được khóa trong cấu hình version `fsrs6-default-1`, desired retention 0.90, learning steps 1 và 10 phút, relearning step 10 phút, maximum interval 36500 ngày; tắt fuzzing để kết quả lặp lại được. Port phần scheduler sang Java theo [py-fsrs v6.3.3](https://github.com/open-spaced-repetition/py-fsrs/releases/tag/v6.3.3), cấu hình chính xác bộ tham số và policy vừa nêu; lưu fixtures đầu ra của bản tham chiếu trong repository và thêm golden tests cho 4 rating, thẻ mới, same-day, quá hạn và đổi ngày UTC. Không huấn luyện tham số cá nhân trong MVP. Mọi event lưu scheduler version; nâng version không được tự sửa lịch cũ mà phải có migration/replay được kiểm thử.

## UC 05 Duyệt và xuất bản

Editor tạo draft revision với sense/cặp/ví dụ; gửi duyệt chỉ khi có hai ngôn ngữ, reading tiếng Nhật, ít nhất một ví dụ song ngữ, usage note, nguồn/giấy phép nội dung, và không có tiếng Việt trong trường học. Publisher khác người tạo duyệt hoặc trả về draft kèm lý do. Publish trong transaction: kiểm tra version bản nháp chưa đổi, chuyển revision thành published, cập nhật pointer current, ghi audit log và outbox invalidation. Client đọc ETag mới; revision cũ còn phục vụ lịch sử nhưng không xuất hiện trong search. Thu hồi khẩn cấp archive pair, loại khỏi due và gửi `retiredPairIds` khi sync.

## UC 06 Dashboard

Dashboard đọc schedule, attempt, activity và learning session đã commit. Ngày học dùng timezone IANA của user tại thời điểm event; lưu `timezone_at_event` và `local_date`, nên đổi timezone không tính lại streak quá khứ. Streak cần ít nhất một activity đã áp dụng trong ngày; mục tiêu phút lấy từ `active_seconds` của session: client gửi heartbeat tăng sequence khi màn hình học ở foreground, server cộng tối đa 30 giây dựa trên thời gian server giữa hai heartbeat hợp lệ và bỏ heartbeat trùng. Session tự kết thúc sau 2 phút không có heartbeat; không tính thời gian app ở background hoặc offline chưa đồng bộ. Đây là ước lượng thời gian học chủ động, không phải thời gian sử dụng điện thoại chính xác. Không có activity trả 0, không trả null hoặc bịa level. Projection trễ có `asOf`; đường đọc nhất quán với dữ liệu mới nhất khi user vừa nộp bài bằng cách tính phần mới từ event đã commit.

# 6. Offline và đồng bộ nhiều thiết bị

**MVP:** chỉ cache nội dung học đã xuất bản và audio được phép lưu, có manifest `contentRevisionId`, checksum, hạn sử dụng và nút xóa cache. Mất mạng khi submit hiển thị “chưa lưu trên máy chủ” và không tăng tiến độ server; không hứa offline review trong MVP. Đây là ranh giới rõ ràng để tránh mất kết quả học.

**Giai đoạn sau MVP:** dùng IndexedDB có schema/version chứa hàng đợi immutable `pending_review_events` với `eventId`, `pairId`, `direction`, `pairRevisionId`, `baseVersion`, `rating`, `occurredAtClient`, `createdOnDeviceSequence`, payload hash và trạng thái sync. Access token chỉ ở bộ nhớ phiên; refresh token trong HttpOnly Secure SameSite cookie, không lưu secret trong IndexedDB/localStorage. App xếp event cùng một card theo sequence thiết bị, gửi từng event tới API khi có mạng; `occurredAtClient` chỉ phục vụ lịch sử hiển thị, server dùng `receivedAt` để tính scheduler.

Khi hai thiết bị cùng ôn một version, request được server commit đầu tiên thắng; request sau nhận `409 STALE_REVIEW` và không được tính streak/schedule. Client đánh dấu event là `conflicted`, thông báo “Thẻ đã được ôn trên thiết bị khác; hãy ôn lại để ghi kết quả mới”, tải schedule mới và cho người dùng review lại. Không tự replay rating cũ trên version mới. Retry sau timeout giữ nguyên `eventId`. Mất mạng sau khi server đã commit được giải quyết bằng idempotency. Người dùng có thể xem event pending/conflicted; xóa pending cần xác nhận trong UI vì đó là dữ liệu học chưa đồng bộ.

API sync content dùng cursor theo `published_at, id` và trả `upserts`, `retiredIds`, `nextCursor`. Cursor là opaque, được ký hoặc lưu server-side; snapshot pagination ổn định. Nếu cursor quá cũ hoặc content schema đổi, trả `410 SYNC_RESET_REQUIRED` để client tải lại manifest. Offline cache chỉ chứa content published; quyền sở hữu user luôn kiểm tra lại khi nộp event.

# 7. API contract v1

Base URL `/api/v1`. JSON UTF-8, tên trường camelCase, UUID chuẩn, UTC ISO 8601 có `Z`. Auth bằng `Authorization: Bearer` trừ endpoints auth/public catalog đã đánh dấu. Collection dùng `limit` 1–50 và opaque `cursor`; không trả `total` nếu việc đếm tốn kém. Với review dùng `eventId`, với nộp bài dùng `attemptId`, với study dùng `activityEventId` làm khóa idempotency UUID v4; không yêu cầu thêm header `Idempotency-Key` cho ba endpoint này. Các POST khác có side effect nhận header `Idempotency-Key` UUID v4. Server giữ kết quả và request hash ít nhất 30 ngày theo user + loại thao tác. Mọi write trả `requestId`; lỗi dùng Problem Details mở rộng `code`, `traceId`, `details` và không chứa stack trace. API không nhận userId từ client cho dữ liệu cá nhân.

| Method và path | Quyền | Input chính | Thành công | Lỗi đặc thù |
|---|---|---|---|---|
| GET `/auth/csrf` | Public | — | 200 CSRF token; cookie CSRF mới | — |
| POST `/auth/register` | Public | email, password, CSRF header | 202 trạng thái chung, không trả userId | 400, 403 CSRF, 429 |
| POST `/auth/verify-email` | Public | token | 200 verified | 400 TOKEN_INVALID, 410 TOKEN_EXPIRED |
| POST `/auth/resend-verification` | Public | email | 202 (không lộ email tồn tại) | 429 |
| POST `/auth/login` | Public | email, password, deviceLabel, CSRF header | 200 accessToken/expiresIn + refresh cookie; không trả refreshToken trong JSON | 401, 403 EMAIL_UNVERIFIED/CSRF, 429 |
| POST `/auth/refresh` | Browser có refresh cookie | refresh cookie + CSRF header | 200 accessToken/expiresIn + refresh cookie mới | 401 TOKEN_REUSED/REVOKED, 403 CSRF |
| POST `/auth/logout` | Browser có refresh cookie | refresh cookie + CSRF header | 204, cookie bị xóa và session thu hồi | 401, 403 CSRF |
| POST `/auth/forgot-password` | Public | email | 202 chung | 429 |
| POST `/auth/reset-password` | Public | token, newPassword | 204 | 400, 410 |
| GET/PUT `/users/me` | Learner | profile fields, version khi PUT | 200 profile | 400, 409 |
| POST `/users/me/export` | Learner | format=json | 202 export job ID | 401, 429 |
| DELETE `/users/me` | Learner | password hoặc xác thực lại, reason tùy chọn | 202 deletion request | 401, 409 |
| GET `/vocabulary` | Public | query, sourceLanguage, level, cursor, limit | 200 list | 400 |
| GET `/pairs/{id}` | Public | ID | 200 pair/revision/examples | 404, 410 |
| PUT/DELETE `/users/me/favorites/{pairId}` | Learner | ID | 204 | 404, 410 |
| GET `/lessons` | Public | levelEn, levelJa, cursor, limit | 200 list | 400 |
| GET `/lessons/{id}` | Public | ID | 200 published revision | 404 |
| POST `/lessons/{id}/start` | Learner | optional idempotency key | 200 session snapshot | 404, 410 |
| PUT `/lessons/{id}/checkpoint` | Learner | revisionId, position, version | 200 progress/version | 409 |
| POST `/lessons/{id}/attempts` | Learner | attemptId, revisionId, answers | 200 score/results/progress | 400, 409, 422 |
| POST `/pairs/{id}/study` | Learner | activityEventId | 200 schedules | 409, 410 |
| GET `/reviews/due` | Learner | direction, limit | 200 cards/version | 400 |
| POST `/reviews` | Learner | eventId, pairId, pairRevisionId, direction, baseVersion, rating | 200 new schedule | 400, 404, 409 |
| GET `/reviews/history` | Learner | cursor, limit | 200 list | 400 |
| POST `/learning/sessions` | Learner | mode lesson/review, targetId | 201 sessionId | 400, 404 |
| POST `/learning/sessions/{id}/heartbeat` | Learner | sequence tăng dần | 200 activeSeconds | 400, 404, 409 |
| POST `/learning/sessions/{id}/end` | Learner | sessionId | 200 activeSeconds | 404 |
| GET `/progress/dashboard` | Learner | timezone from profile | 200 totals/asOf | 401 |
| GET `/admin/pairs` | Editor/Publisher | status, cursor | 200 list | 403 |
| POST `/admin/pairs` | Editor | draft DTO | 201 draft ID/version | 400, 422 |
| PUT `/admin/pairs/{id}/draft` | Editor | DTO, version | 200 new version | 409 |
| POST `/admin/pairs/{id}/submit` | Editor | version | 200 in_review | 409, 422 |
| POST `/admin/pairs/{id}/approve` | Publisher | version | 200 approved | 403, 409, 422 |
| POST `/admin/pairs/{id}/publish` | Publisher | version | 200 published revision | 403, 409, 422 |
| POST `/admin/pairs/{id}/archive` | Publisher | reason, version | 200 archived | 403, 409 |
| POST `/admin/lessons` | Editor | draft lesson DTO | 201 draft ID/version | 400, 422 |
| PUT `/admin/lessons/{id}/draft` | Editor | DTO, version | 200 new version | 409 |
| POST `/admin/lessons/{id}/submit` | Editor | version | 200 in_review | 409, 422 |
| POST `/admin/lessons/{id}/approve` | Publisher | version | 200 approved | 403, 409, 422 |
| POST `/admin/lessons/{id}/publish` | Publisher | version | 200 published revision | 403, 409, 422 |
| GET `/admin/users` | Admin | query, cursor, limit | 200 limited account list | 403 |
| PUT `/admin/users/{id}/roles` | Admin | roles, version, reason | 200 user roles/version | 403, 409 |

**Ví dụ search:** `GET /api/v1/vocabulary?query=improve&sourceLanguage=en&limit=20` trả `{"data":[{"lexemeId":"…","lemma":"improve","senses":[{"senseId":"…","definitionEn":"to become better at a skill","pairs":[{"pairId":"…","revisionId":"…","target":"上達する","reading":"じょうたつする","contextEn":"improve a skill"}]}]}],"nextCursor":null}`. Một term có thể có nhiều sense và nhiều pair; API không rút về một object.

**Ví dụ review:** `POST /api/v1/reviews` với `{"eventId":"<uuid>","pairId":"<uuid>","pairRevisionId":"<uuid>","direction":"en_to_ja","baseVersion":2,"rating":3,"responseTimeMs":4200}` trả `{"data":{"accepted":true,"scheduleVersion":3,"dueAt":"2026-11-18T10:00:00Z","state":"review"},"requestId":"<uuid>"}`. `dueAt` chỉ là ví dụ hình dạng, không phải kỳ vọng FSRS cho mọi thẻ. 409 `STALE_REVIEW` trả `currentScheduleVersion` để client tải lại, không giả là đã lưu.

**Ví dụ nộp bài:** request chứa `attemptId`, `lessonRevisionId`, `answers:[{"questionId":"…","selectedOptionId":"…"}]`. Response có `score` 0–100, `correctCount`, `totalCount`, `results` theo câu hỏi với `isCorrect`, `correctOptionId`, `explanation` sau khi nộp; GET đề bài trước đó tuyệt đối không trả `isCorrect`. Câu hỏi loại điền từ hoặc dịch câu nằm ngoài MVP cho đến khi có rubric chấm và contract riêng.

**Trạng thái lỗi:** 400 sai cú pháp/validation cơ bản; 401 thiếu hoặc sai xác thực; 403 có phiên nhưng thiếu quyền/ownership; 404 ID không tồn tại hoặc không nên tiết lộ; 409 version/idempotency conflict; 410 revision/token/sync cursor hết hiệu lực; 422 dữ liệu có cú pháp hợp lệ nhưng vi phạm quy tắc nội dung; 429 kèm `Retry-After`; 503 cho dependency tạm lỗi, không biến thành 200. OpenAPI phải được sinh từ code và chạy contract test trong CI.

# 8. Bảo mật, quyền và quyền riêng tư

**Auth:** Spring Security quản lý xác thực, phân quyền và lockout; dùng PasswordEncoder được hỗ trợ để băm password, không tự viết thuật toán. Password tối thiểu 12 ký tự, kiểm tra mật khẩu phổ biến. Access JWT sống 15 phút, issuer/audience/signature/expiry được validate, khóa ký trong secret manager và có `kid` để xoay. Refresh token ngẫu nhiên ≥ 256 bit, DB chỉ lưu hash; TTL 30 ngày, rotation mỗi lần dùng. Transaction consume token cũ và tạo token mới; dùng lại token đã consume thu hồi toàn bộ family và ghi security event. Logout thu hồi session; đổi mật khẩu/disable user thu hồi mọi family. Có clock skew tối đa 60 giây.

**Browser learner/CMS:** [ADR 0004](../adr/0004-browser-auth-boundary.md) chốt web/API cùng origin, refresh token chỉ trong HttpOnly Secure SameSite=Lax cookie, access token ở bộ nhớ, CSRF header cho mọi method ghi (gồm register/login/refresh/logout). Bảng API §7 đã bỏ `refreshToken` JSON và `EMAIL_EXISTS`; đăng ký trả 202 chung để giảm dò tài khoản. CORS chỉ cho origin web chính thức; không dùng wildcard với credential. Không lưu token trong localStorage/IndexedDB. Không log token, password, reset link hay nội dung ghi âm.

| Endpoint/đối tượng | Learner | Editor | Publisher | Admin |
|---|---|---|---|---|
| Nội dung published | Đọc | Đọc | Đọc | Đọc |
| Favorites, lesson progress, review | Chỉ của mình | Chỉ của mình nếu có learner account | Tương tự | Không tự ý đọc dữ liệu cá nhân |
| Draft content | Không | Tạo/sửa bản mình được phân công | Đọc và trả duyệt | Theo quyền phân công |
| Approve/publish/archive | Không | Không | Có, trừ bản tự tạo | Có khi được cấp quyền publisher rõ ràng |
| Role/user admin | Không | Không | Không | Có và được audit |

Ownership luôn lấy từ JWT `sub`, không từ body/query. Các route `/{id}` cho dữ liệu cá nhân trả 404 nếu không thuộc user để tránh lộ tồn tại. Admin đọc dữ liệu cá nhân chỉ qua tác vụ hỗ trợ có lý do và audit, không qua quyền mặc định.

**Rate limit đề xuất ban đầu:** login 5 lần/15 phút theo cặp IP + normalized email; register 3 lần/giờ/IP; resend/reset 3 lần/giờ/email và 10 lần/giờ/IP; review 120 lần/phút/user; search 60 lần/phút/IP hoặc 120 lần/phút/user; Admin write 30 lần/phút/user. Giới hạn áp dụng ở API sau reverse proxy tin cậy, trả 429 với `Retry-After`. Điều chỉnh sau telemetry, không dùng IP làm khóa duy nhất cho tài khoản ở mạng dùng chung.

**Dữ liệu cá nhân:** email và learning history nằm trong DB mã hóa lưu trữ của provider; TLS 1.2+ khi truyền. Backup mã hóa, chỉ role vận hành được đọc. User có chức năng xuất lịch sử và yêu cầu xóa; xóa tài khoản thu hồi token ngay, sau thời hạn giữ 30 ngày xóa hoặc ẩn danh PII trong event theo chính sách công bố; audit bảo mật giữ 90 ngày với ID đã giả danh. Không đưa email hoặc lịch sử cá nhân vào AI prompt trừ khi người dùng chọn tính năng đó và policy được công bố. Audio do người dùng ghi không thuộc MVP.

# 9. Hiệu năng, độ tin cậy và vận hành

| NFR | Mục tiêu đo được | Phương pháp nghiệm thu |
|---|---|---|
| Đọc nội dung | P95 ≤ 300 ms ở API, không kể tải audio; lỗi 5xx < 1% | k6 30 phút, dữ liệu 500 pair/100 lesson, 100 concurrent pilot; công bố cấu hình máy |
| Ghi review | P95 ≤ 500 ms, không mất/nhân đôi event đã 200 | load test 50 submit/s, retry và fault injection |
| Quy mô mở rộng | 1.000 concurrent khi nâng cấp hạ tầng, không dùng làm gate pilot | run riêng sau sizing; tỷ lệ 70% read, 20% review, 10% auth/other |
| Availability | 99,5% theo tháng cho API trong production | synthetic probe mỗi phút, loại maintenance đã thông báo |
| Backup | RPO ≤ 24 giờ, RTO ≤ 4 giờ giai đoạn MVP | backup tự động hằng ngày, diễn tập restore hàng quý vào môi trường cách ly |
| Dữ liệu | 0 event đã ACK bị mất; 0 review event áp dụng hai lần | integration/concurrency test + đối soát tuần |
| Offline đọc | Nội dung đã cache mở được 24 giờ mất mạng | Browser PWA test ở network offline trên desktop và mobile; kiểm service worker không cache dữ liệu riêng tư |
| PWA | Manifest hợp lệ, app shell có offline fallback, cài đặt được trên browser hỗ trợ; không hứa native/ghi review offline | Browser E2E, Lighthouse/DevTools và kiểm thủ công trên thiết bị đại diện |
| Unicode | Nhật/Anh và kana không hỏng qua DB/API/search | corpus có Kanji, kana, dấu câu, NFC/NFD |

Tối thiểu hai metric cảnh báo: 5xx > 2% trong 5 phút; review submit failure > 1% trong 5 phút. Theo dõi DB connections, worker outbox lag, email failure, storage error, latency P50/P95/P99; trace ID xuyên API/worker. Log JSON có `requestId`, module, status, latency, user ID đã băm; không log payload chứa secret. Health endpoint tách liveness (process) và readiness (DB/migration tương thích). Redis chỉ thêm khi profile cho thấy query/cache là nút thắt; cache invalidation phải có event publish.

**Triển khai:** CI chạy Java format/build/unit, integration PostgreSQL thật, OpenAPI contract, React/TypeScript lint/typecheck/unit/build, browser E2E cho luồng chính và dependency scan. Migration chạy một lần qua migrator trước rollout; migration phá vỡ tương thích dùng expand → deploy → backfill → contract, không tự chạy migration từ mọi API replica. Staging dùng dữ liệu giả, smoke test đăng ký → verify → học → review → publish; production canary/rollback image. Rollback code không rollback event đã commit; schema migration phải tương thích bản trước hoặc có kế hoạch phục hồi dữ liệu. Object storage có lifecycle và quyền đọc giới hạn theo trạng thái published.

# 10. Tính năng sau MVP có contract riêng

**Google login:** OAuth/OIDC Authorization Code + PKCE; backend xác minh ID token issuer, audience, nonce và email_verified; liên kết tài khoản hiện hữu chỉ sau khi người dùng đã đăng nhập hoặc chứng minh sở hữu email. Không tự ghép hai tài khoản theo email chưa xác minh. Bảng `external_logins(user_id,provider,provider_subject)` unique provider/subject. Quyền và refresh session vẫn do hệ thống phát hành.

**AI quiz cá nhân:** `POST /ai/quiz-jobs` nhận `pairIds` đã published, difficulty và count ≤ 10, trả 202 jobId; `GET /ai/quiz-jobs/{id}` chỉ chủ sở hữu đọc. Bảng `ai_jobs(id,user_id,status,input_hash,provider,model,prompt_version,result,created_at,expires_at)`. Worker có timeout 20 giây, tối đa 2 retry, quota 3 job/ngày/user ban đầu. JSON schema hợp lệ chưa đủ: câu hỏi phải chỉ tham chiếu pair published, đáp án và giải thích phải khớp dữ liệu duyệt; trường hợp không xác minh được trả `needs_review` hoặc lỗi, không hiển thị như bài kiểm tra có thẩm quyền. AI không ghi vào catalog hay kết quả mastery. Không gửi email/PII cho provider. Mọi nội dung AI đưa vào catalog đi qua cùng UC 05 và người duyệt.

**Luyện phát âm:** chỉ thiết kế sau khi chọn speech provider, consent, retention, chính sách xóa và thước đo chấm điểm bằng bộ dữ liệu song ngữ. Kết quả speech model là phản hồi tham khảo, không tự đổi mastery.

**Thanh toán/cộng đồng:** ngoài phạm vi hiện tại; không tạo bảng hoặc service trước khi có yêu cầu sản phẩm, mô hình doanh thu và pháp lý cụ thể.

# 11. Kiểm thử, backlog và Definition of Done

| Sprint/epic | Công việc có thể giao | Gate hoàn thành |
|---|---|---|
| E0 Foundation | Spring Boot/React PWA skeleton, Compose, migration, CI, OpenAPI, telemetry | `docker compose up`, health/readiness, CI xanh |
| E1 Auth | Spring Security user UUID, email outbox, verify/reset, refresh rotation, role/ownership | retry email, reuse refresh, IDOR test |
| E2 Content | concept/lexeme/sense/pair revision, source/license, curriculum program/level/unit/activity revision, CMS publish/import | 100 cặp + 3 unit pilot; 500 cặp cho P2, mọi activity/audio có provenance và người duyệt |
| E3 Learning | lesson/activity từ/ngữ pháp/đọc/nghe, checkpoint, câu hỏi/attempt, transcript, skill progress | Luồng học đủ một unit; retry/đồng thời không nhân điểm, chấm từ server, không lộ đáp án |
| E4 Review | FSRS-6 port, schedule hai chiều, event/idempotency/concurrency | golden vectors, 2 thiết bị, rollback, load test |
| E5 Progress | dashboard, timezone/streak, favorite, lịch sử | đối soát với event và timezone test |
| E6 Release | responsive web/PWA UX/accessibility, audio, backup/restore, staging/prod | toàn bộ acceptance và security gate |

**Bộ kiểm thử bắt buộc:** (1) một lexeme hai sense cho hai cặp tiếng Nhật khác nhau; (2) một pair có hai reading và nhiều ví dụ; (3) Editor không tự duyệt; (4) draft không lọt search; (5) publish revision mới không đổi review event cũ; (6) hai chiều của một pair độc lập; (7) gửi cùng event 10 lần chỉ có một review; (8) cùng event ID khác payload bị 409; (9) hai thiết bị cùng baseVersion chỉ một commit; (10) DB lỗi giữa ghi event và schedule rollback cả hai; (11) user A không xem/sửa schedule user B; (12) refresh token reuse thu hồi family; (13) quiz GET không lộ đáp án; (14) timezone đổi không tính lại streak cũ; (15) nội dung bị archive không còn trong due/search; (16) offline cache không hiển thị là đã lưu khi submit thất bại; (17) restore backup và kiểm tra FK/event counts.

**Definition of Done cho MVP công khai:** các endpoint MVP trong §7 và `product-learning-spec.md` §7 có OpenAPI, validation và test; không có tiếng Việt trong học liệu; 500 pair được người khác người tạo duyệt; các unit N5 công bố có bài từ/ngữ pháp/đọc/nghe, audio + transcript, unit check và provenance; bài học và bài tập dùng đúng pair revision; lịch ôn theo FSRS-6 có golden tests; idempotency và race test qua PostgreSQL thật; role và ownership test; web responsive/PWA chạy các luồng chính trên desktop và mobile browser; backup restore thành công; dashboard đối soát; load test đạt ngưỡng pilot; CI/CD và runbook sự cố đã chạy thử. Nếu một gate chưa đạt, không tự gọi sản phẩm là hoàn tất.

**Quy tắc thay đổi:** mọi thay đổi API/schema phải cập nhật migration, OpenAPI, client DTO, test và tài liệu cùng PR. Mọi thay đổi semantic pair giữ audit trail và xác định rõ giữ hay reset schedule. Quyết định sản phẩm mới phải có ADR với lựa chọn, lý do, tác động dữ liệu, rollback và người duyệt.

# 12. Validation, giao diện và xử lý lỗi chi tiết

## DTO và validation theo nhóm endpoint

| Nhóm | Giới hạn request | Bất biến response |
|---|---|---|
| Register/login | Email ≤ 254 ký tự, chuẩn hóa để tìm; password 12–128 ký tự, không trim; deviceLabel ≤ 80; không nhận role từ client | 202 đăng ký không trả token; login trả access JWT và refresh secret đúng một lần |
| Profile | `knownLanguage` và `targetLanguage` khác nhau, thuộc en/ja; `englishLevel` JSON null hoặc A2/B1/B2/C1; `japaneseLevel` JSON null hoặc N5/N4/N3/N2/N1; `dailyGoalMinutes` 5–120, `timezone` IANA | Trả `version` để PUT có điều kiện; thay timezone chỉ ảnh hưởng event mới; không dùng `preferredDirection` làm thay thế chương trình học |
| Search | `query` 1–100 Unicode code point sau trim; sourceLanguage en/ja; limit 1–50; cursor opaque tối đa 2 KiB | Sắp theo exact match → prefix → ID; một lexeme chứa nhiều sense; `nextCursor` null khi hết |
| Pair draft | 2 sense đúng ngôn ngữ, display 1–255 ký tự, readings JA không rỗng, context 1–1000, 1–10 ví dụ mỗi câu 1–500, source/license bắt buộc | Publish lỗi 422 kèm đường dẫn field, không biến draft thành published một phần |
| Lesson draft | title 1–120, objective 1–500, 1–30 item, 1–20 câu hỏi; mỗi MCQ 2–6 option và đúng một đáp án | GET learner không lộ đáp án; revision immutable sau publish |
| Checkpoint | revisionId UUID, position 0..itemCount, version bigint ≥ 0 | Chỉ cho nhảy đúng bước tiếp theo; trả version mới |
| Learning session | mode lesson/review, targetId UUID; heartbeat sequence tăng dần | Mỗi heartbeat hợp lệ cộng tối đa 30 giây; duplicate không cộng lần hai |
| Attempt | attemptId UUID v4, answers đủ một entry cho mỗi question, không trùng questionId, selectedOptionId phải thuộc question | Score = round(100 × correct/total); total > 0; kết quả được giữ để retry |
| Review | eventId UUID v4, pairId/revisionId UUID, direction enum, baseVersion ≥ 0, rating 1–4, responseTimeMs 0–600000 hoặc null | Trả version tăng đúng 1, state, dueAt UTC; duplicate giữ nguyên response |
| Admin role update | role thuộc Learner/Editor/Publisher/Admin; version bắt buộc; reason 10–500 ký tự | Không cho xóa Admin cuối cùng; tất cả grant/revoke vào audit log |

**Problem Details mẫu:** `{"type":"https://jalish.example/errors/stale-review","title":"Review state changed","status":409,"code":"STALE_REVIEW","traceId":"…","details":{"currentScheduleVersion":3}}`. `type` là URI tài liệu lỗi thuộc domain thực khi triển khai; không dùng example domain làm URL production. Validation 400 trả danh sách `details.fields`; 422 dành cho quy tắc nghiệp vụ có cú pháp đúng. Các endpoint idempotent phải trả cùng status/body (trừ `requestId` mới nếu gateway tạo) khi retry đúng payload.

**Lỗi phụ thuộc:** email provider lỗi sau đăng ký giữ user pending và outbox retry; object storage lỗi khi publish audio giữ revision chưa publish; DB timeout trước commit trả 503 và client retry cùng event ID; timeout sau commit được phân giải qua idempotency; worker quá số lần retry đưa vào dead-letter view và cảnh báo, không xóa outbox.

## Màn hình tối thiểu và trạng thái UI

| Màn hình | Dữ liệu và thao tác | Empty/error/offline |
|---|---|---|
| Đăng ký/xác minh | Email, password, resend link | Hiển thị pending, expired, rate limit; không lộ token |
| Onboarding | Hai level độc lập, timezone, goal, preferred direction | Không cho bắt đầu lesson trước khi lưu profile hợp lệ |
| Home | Due count theo hai chiều, lesson tiếp, streak/asOf | 0 due có trạng thái hoàn thành; lỗi tiến độ hiển thị retry |
| Search/Pair | Sense, context, reading, ví dụ, audio nếu có, favorite, “đã học” | 0 kết quả; nội dung archive được báo thu hồi; offline chỉ nội dung cache |
| Lesson | Objective, section tuần tự, checkpoint, quiz | Thoát và mở lại theo checkpoint; không hiển thị đáp án trước submit |
| Review | Front → reveal → rating; thanh tiến độ và due | Không cho rating trước reveal; stale review tải trạng thái mới |
| History/Profile | Hai chiều, timezone, goal, export/delete | Không có lịch sử trả số 0; action nguy cơ cao yêu cầu xác thực lại |
| CMS | Draft, validation, review diff, approve/publish/archive, audit | Editor không tự approve; lỗi publish giữ nguyên draft |

**Accessibility:** chữ Nhật và kana không bị cắt ở browser zoom/text scale 200%; nút rating có nhãn đọc được, không dựa duy nhất vào màu; mọi thao tác học chính dùng được bằng screen reader và bàn phím trên CMS; audio có text tương ứng. Kiểm thử ít nhất Chrome Android với TalkBack, Safari iOS với VoiceOver và trình duyệt desktop cho learner/CMS tại 320/768/1280 px; kiểm keyboard navigation, focus và text scale 200%.

**Tính nhất quán API/client:** client sinh DTO từ OpenAPI hoặc kiểm tra schema trong CI; mỗi trạng thái loading/empty/error/partial-sync có UI riêng. Không coi timeout là thất bại chắc chắn của thao tác ghi; client giữ event ID cũ khi thử lại. Nút submit bị khóa trong lúc chờ nhưng server vẫn là nơi chống trùng.

# 13. Nguồn và quyết định cần kiểm chứng khi triển khai

- [Nihongo Sekai](https://github.com/LuongFu/SWRT_D11-RT01_Nihongo_Sekai): tham khảo cấu trúc khóa học, tiến độ và phân quyền; không chọn .NET theo repo này và không dùng giỏ hàng.

- [AppHocTiengNhat](https://github.com/nguyenkyanh2003/AppHocTIengNhat): tham khảo vòng học tập, feature boundaries và API phân tầng; phạm vi offline trong README là cache nội dung đọc, không quyết định stack JaLish.

- [OboeProject](https://github.com/OboeProjectTeam/OboeProject): tham khảo CMS, không lấy forum, chat, thanh toán hoặc hạ tầng tự động mở rộng vào MVP.

- [FSRS-6 algorithm](https://github.com/open-spaced-repetition/awesome-fsrs/wiki/The-Algorithm) và [py-fsrs v6.3.3](https://github.com/open-spaced-repetition/py-fsrs/releases/tag/v6.3.3): công thức và bản tham chiếu cố định cho port Java; fixtures golden vectors được commit trong E4.

- [Spring Boot SQL reference](https://docs.spring.io/spring-boot/reference/data/sql.html): hướng dẫn chính thức về SQL/JPA. [ADR 0001](../adr/0001-stack-and-platform.md) ghi stack JaLish đã chốt.

**ADR bắt buộc trước khi E4/E6 hoàn thành:** (1) sizing EC2/managed PostgreSQL và chi phí sau load test; (2) nguồn/giấy phép của bộ 500 cặp và audio; (3) chính sách retention/xóa dữ liệu theo thị trường phát hành; (4) kết quả load test thực tế để điều chỉnh capacity. Các ADR này là đầu ra triển khai có người chịu trách nhiệm, không phải khoảng trống để lập trình viên tùy đoán.
