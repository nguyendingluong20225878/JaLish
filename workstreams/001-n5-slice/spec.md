# Spec — Local N5 slice

Tham chiếu [product learning spec](../../docs/spec/product-learning-spec.md) §2, §5, §8, [system spec](../../docs/spec/system-spec.md) §7 và [ADR 0002](../../docs/adr/0002-local-demo-slice.md).

## Flow và nội dung

Một hướng triển khai thật: English → 日本語, target N5. Màn chọn chiều vẫn cho người dùng nhận biết English through Japanese là chương trình riêng chưa có trong demo. Unit `Self-introduction` có mục tiêu, ví dụ, vocabulary theo sense, mẫu `A は B です`, bài đọc ngắn, transcript hội thoại và một câu MCQ mẫu. Không dùng tiếng Việt trong học liệu/feedback. Browser speech synthesis là mock, không ghi nhận đã hoàn tất listening.

`Preview · not saved` là flow độc lập trong React. `Connected demo` tạo session và luôn chờ ACK. Khi network lỗi, giữ `attemptId`/`eventId` để retry; không báo thành công. Rating chỉ hiện sau reveal. Sau stale review, tải schedule mới và yêu cầu reveal/rating mới.

## API demo `/api/v1`

Chỉ bật khi `JALISH_DEMO_ENABLED=true`. Same-origin, cookie `jalish_demo` HttpOnly SameSite=Lax, POST yêu cầu `X-JaLish-Demo: 1`. JSON camelCase; lỗi `{code,message,requestId}`. Không nhận `userId` từ client.

Khi PostgreSQL tạm thời không khả dụng, endpoint demo trả `503 DEPENDENCY_UNAVAILABLE` với cùng JSON lỗi; client không coi đây là ACK của thao tác ghi và retry cùng `attemptId`/`eventId` và payload. Contract chi tiết và eval nằm ở [workstream 003](../003-db-outage-error/spec.md).

| Endpoint | Input | Response | Lỗi |
|---|---|---|---|
| `POST /demo/sessions` | `{}` | `{mode, profile}` + cookie | 403 disabled |
| `PUT /demo/profile` | `{knownLanguage,targetLanguage,knownLevel,targetLevel}` | `{profile}` | 400 invalid, 401 missing session |
| `GET /demo/unit` | cookie | `{unit, progress}` sans correct answer | 401 |
| `POST /demo/attempts` | `{attemptId,questionId,optionId,unitRevisionId}` | `{correct,correctOptionId,explanation,reviewReady}` | 409 reused ID with other payload/revision |
| `GET /demo/reviews?direction=...` | cookie, direction | `{cards:[{pairId,pairRevisionId,front,context,answer,reading,version}]}` | 400 direction, 401 |
| `POST /demo/reviews` | `{eventId,pairId,pairRevisionId,direction,baseVersion,rating}` | `{accepted,scheduleVersion,dueAt}` | 409 reused ID/payload or stale version; 404 pair not assigned |

GET review chứa answer cho self-review; UI chỉ đưa vào DOM sau reveal. GET unit và question không chứa `correctOptionId`, `isCorrect` hay explanation của đáp án.
Springdoc sinh OpenAPI từ các route đang bật tại `/v3/api-docs`; integration test xác nhận các route demo hiện trong tài liệu. Client TypeScript DTO ở `apps/web/src/features/lesson/types.ts` và API adapter ở `api.ts` đi cùng contract này.

## Schema và transaction

Flyway tạo `demo_learners`, `demo_sessions`, `demo_profiles`, `demo_units`, `demo_senses`, `demo_pairs`, `demo_questions`, `demo_options`, `demo_attempts`, `demo_schedules`, `demo_review_events`. Cặp nối một sense `en` và một sense `ja` bằng FK; UUID/revision không đổi. FK, CHECK, unique `(learner_id, attempt_id)` và `(learner_id, event_id)` ở DB. Session không nhận ID qua request. Review lock learner row trước khi kiểm idempotency và schedule; insert event + update schedule trong một transaction. Hai chiều là hai hàng schedule. Không cache response cá nhân. Local demo profile chỉ nhận `en → ja`, known level `A2/B1/B2/C1/unknown`, target `N5`.

## State inventory

| State | Nội dung/action |
|---|---|
| loading | Chỉ báo đang tải, không giả là trống |
| empty | Chưa có due cards; đường về unit |
| error/offline | Giữ input và event ID; retry; không báo đã lưu |
| lesson/practice | Chọn đáp án; không thấy correct flag |
| result | Hiện đúng/sai và giải thích sau ACK hoặc trong preview rõ nhãn |
| review front/revealed/sending | Không rating trước reveal; khóa nút khi gửi |
| stale | Tải version mới; yêu cầu ôn lại |

### Trạng thái khi chưa xác nhận thao tác ghi

| State | Dữ liệu hiển thị | Action | Thông điệp | Trigger |
|---|---|---|---|---|
| attempt sending | Câu hỏi và lựa chọn đã khóa | Chờ | Checking answer… | Submit lần đầu hoặc retry |
| attempt unconfirmed | Câu hỏi và lựa chọn đã khóa, giữ `attemptId` | Retry cùng ID; rời phiên có chủ đích | Could not confirm; submission may already have arrived | Timeout/lỗi mạng trước ACK |
| review sending | Front, answer đã reveal, rating đang gửi | Chờ | Saving your review… | Gửi rating |
| review unconfirmed | Card/revision/version/rating đã chọn, giữ `eventId` | Retry cùng ID/rating; rời phiên có chủ đích | Could not confirm; review may already have arrived | Timeout/lỗi mạng trước ACK |
| confirmed | Kết quả attempt hoặc card kế tiếp | Tiếp tục | Saved chỉ sau ACK | Server trả 200 |
| stale | Card mới nếu GET thành công, answer lại ẩn | Reveal/rate mới; tải lại khi GET lỗi | Card changed on another device | Server trả 409 |

Điều hướng chính và chuyển chiều review bị khóa trong trạng thái sending/unconfirmed. Hành động rời phiên xóa mã retry chỉ sau khi người học chọn rõ, không tuyên bố thao tác cũ đã thất bại hay đã lưu. Đây là quyết định UI cho local demo; API/schema không đổi.

Trong `Preview · not saved`, state lab còn mô tả riêng `loading`, `empty`, `offline`, `error` và `stale` để kiểm copy và layout. Đây là trạng thái minh họa, không phát request hoặc xác nhận lưu; từ `empty`, nút `Back to unit` thật sự chuyển về unit.

## Quyết định cần chủ sản phẩm duyệt trước phát hành

- Copy điều hướng bằng tiếng Anh hay tiếng Việt ở bản chính thức.
- Nội dung unit, distractor, reading và audio phải được người biên tập độc lập duyệt, xác nhận nguồn/giấy phép.
- Auth thật và FSRS trước pilot; demo chỉ local.
