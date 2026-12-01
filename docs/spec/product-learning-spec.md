# JaLish — Đặc tả sản phẩm và chương trình học v1.1

Ngày: 18/11/2026. Trạng thái: baseline sản phẩm để thiết kế và chia workstream. Tài liệu này bổ sung cho `system-spec.md`; khi hai tài liệu khác nhau về phạm vi học tập, áp dụng tài liệu này và cập nhật contract kỹ thuật trước khi code. Stack Java Spring Boot + ReactJS web responsive/PWA + PostgreSQL + Docker đã chốt trong [ADR 0001](../adr/0001-stack-and-platform.md); ngôn ngữ viết tài liệu và copy điều hướng vẫn chờ chủ sản phẩm chốt.

## 1. Lời hứa sản phẩm và đối tượng

JaLish giúp người Việt đã biết ít nhất một trong hai ngôn ngữ Nhật/Anh học ngôn ngữ còn lại trực tiếp qua ngôn ngữ mình đã biết, đồng thời ôn lại ngôn ngữ nền. Bài học, câu trả lời, giải thích học thuật và phản hồi AI chỉ dùng tiếng Nhật/Anh. Không định nghĩa người dùng phải đạt cả A2 và N5 trước khi vào app. Onboarding ghi nhận riêng `known_language`, `target_language`, `known_level`, `target_level`, mục tiêu và quyền chọn đổi chiều. Nếu năng lực ngôn ngữ nền quá thấp để hiểu giải thích, hiển thị đề xuất lộ trình dễ hơn; không lén thêm bản dịch tiếng Việt.

Hai chương trình học là hai sản phẩm nội dung riêng: **Japanese through English (JA←EN)** và **English through Japanese (EN←JA)**. Cặp nghĩa và ví dụ có thể dùng chung khi phù hợp; mục tiêu, giải thích ngữ pháp, bài đọc/nghe, đề kiểm tra và rubric của hai chiều phải được biên tập riêng. Chỉ đổi vị trí đáp án không tạo ra một khóa học cho chiều ngược lại. Trình độ Nhật dùng N5→N1 để định hướng; trình độ Anh dùng CEFR A2→C1. Đây là hai trục độc lập, không quy đổi 1:1 và không chứng nhận trình độ.

## 2. Phạm vi phát hành

| Mốc | Phạm vi bắt buộc | Điều kiện công bố |
|---|---|---|
| P0 — prototype | Luồng onboarding → chọn hướng/level → home → unit → lesson → luyện → kết quả → ôn; thêm trạng thái nghe và thi thử ở dạng mock. Dữ liệu giả có nguồn gốc rõ, không gắn nhãn nội dung chính thức. | Người dùng mục tiêu hiểu lộ trình, hoàn thành một luồng trên prototype; vấn đề lớn được ghi và sửa. Không cần backend production. |
| P1 — pilot nội bộ | Japanese through English, lát cắt N5 với ít nhất 3 unit hoàn chỉnh, ít nhất 100 cặp nghĩa đã duyệt; mỗi unit có mục tiêu, nội dung từ/ngữ pháp trong ngữ cảnh, đọc ngắn, nghe có bản chép, luyện tập, kiểm tra và ôn hai chiều. | Toàn bộ nội dung được người khác người tạo duyệt, có quyền sử dụng text/audio, test học và dữ liệu chạy được. Gọi là pilot, không gọi là khóa N5 hoàn chỉnh. |
| P2 — MVP công khai | Japanese through English với các unit N5 được công bố là **phần N5 đã phát hành**, 500 cặp nghĩa có ngữ cảnh đã duyệt, đường học rõ, bài từ/ngữ pháp/đọc/nghe, audio và transcript cho bài nghe, bài kiểm tra cuối unit, tìm kiếm và ôn hai chiều. Bảo mật, CMS, backup, giám sát và gate kỹ thuật trong `system-spec.md` vẫn bắt buộc. | Không tuyên bố "hoàn thành N5" nếu chưa có ma trận nội dung N5 và đánh giá nội dung độc lập. Không tuyên bố thi chính thức. |
| P3 — mở rộng | Phủ đủ ma trận N5, sau đó N4→N1 từng level; chương trình English through Japanese theo CEFR; bài thi thử theo level; ghi âm/phát lại; AI tutor và mô phỏng hội thoại khi đạt gate riêng. | Mỗi level chỉ được gắn nhãn hoàn chỉnh khi đạt gate §3 và §6. |

P1/P2 cho phép người học đảo chiều ở **cặp nghĩa và ôn thẻ**. Chương trình EN←JA đầy đủ là workstream riêng sau khi kiểm chứng pilot JA←EN. Không đánh đồng hai việc. Google login, trả phí, cộng đồng và đồng bộ lượt ôn offline giữ ngoài P2 như baseline cũ.

## 3. Lộ trình và đơn vị học

`Program → Level → Unit → Lesson → Activity`. Mỗi program có ngôn ngữ nền, ngôn ngữ đích, hệ trình độ và phiên bản curriculum. Mỗi level có ma trận mục tiêu theo kỹ năng và quy tắc hoàn tất. Unit gắn một tình huống giao tiếp/chủ đề, mục tiêu quan sát được và kiến thức tiền đề. Lesson có thứ tự, revision bất biến sau xuất bản. Activity có `type`, nội dung, đáp án/rubric, tài nguyên và thời lượng ước tính; cho phép bỏ qua audio khi thiết bị không phát được nhưng đánh dấu kỹ năng nghe chưa hoàn tất.

Một unit chuẩn có: (1) mục tiêu và ví dụ đầu vào; (2) từ/cụm từ theo **nghĩa trong ngữ cảnh**; (3) 1–2 điểm ngữ pháp có ví dụ đối chiếu EN/JA; (4) đoạn đọc ngắn và câu hỏi đọc hiểu; (5) audio hội thoại/độc thoại có transcript và câu hỏi nghe; (6) bài luyện có feedback sau khi nộp; (7) kiểm tra cuối unit; (8) thẻ ôn hai chiều. Loại bài đầu tiên: chọn đáp án, ghép nghĩa theo ngữ cảnh, sắp xếp câu bằng token xác định, chọn thông tin đúng từ đoạn đọc/audio. Bài điền tự do, dịch tự do và chấm nói tự động cần rubric/validator riêng trước khi cho điểm mastery.

Ví dụ lát cắt N5: Unit "Self-introduction" gồm lời chào, tên, quốc tịch/nghề, mẫu `A は B です`, một đoạn giới thiệu, hội thoại ngắn, 5–10 câu luyện và checkpoint. Số lượng này là **fixture thiết kế**, không phải chuẩn chương trình N5. Từng unit thật phải có bảng mục tiêu, đáp án, distractor, giải thích lỗi và người duyệt.

Level không được tự gắn "complete" chỉ vì đủ số cặp từ. Gate nội dung cần: ma trận mục tiêu theo kỹ năng, coverage từng mục tiêu bởi lesson và assessment, kiểm tra chuyên môn bởi người duyệt độc lập, audio/transcript có quyền dùng, bộ câu hỏi đủ đa dạng và lỗi nội dung dưới ngưỡng do team định nghĩa sau pilot. `N5–N1` là roadmap, không phải lời hứa tất cả level có sẵn ngày ra mắt.

## 4. Nguồn dữ liệu và quy trình biên tập

Nguồn chuẩn của JaLish là **học liệu do đội biên soạn và duyệt**, không phải dữ liệu thô lấy về tự xuất bản. [Báo cáo đối chiếu ba repo](../research/reference-repos-audit.md) phân biệt pattern có thể học theo với nội dung chưa đủ quyền để nhập. JMdict/EDRDG có thể dùng để gợi ý mục từ theo [giấy phép EDRDG](https://www.edrdg.org/edrdg/newlic.html). Tatoeba có thể gợi ý câu theo [điều kiện sử dụng corpus](https://en.wiki.tatoeba.org/articles/show/using-the-tatoeba-corpus); quyền audio xét riêng từng bản ghi theo [trang tải xuống](https://tatoeba.org/en/downloads). Các nguồn này không tự cung cấp lộ trình, đáp án đúng trong mọi ngữ cảnh hoặc giấy phép đồng nhất cho mọi asset. Ưu tiên audio tự thu có hợp đồng/chuyển quyền rõ, hoặc TTS có điều khoản cho phép phân phối sản phẩm; không dùng giọng/câu mà chưa xác nhận quyền.

Pipeline: đề xuất nguồn → lưu URL/tác giả/phiên bản/giấy phép/attribution/quyền sửa/khả năng phân phối → biên tập nghĩa và ngữ cảnh → viết mục tiêu, bài, đáp án, distractor, giải thích → kiểm tra ngôn ngữ và âm thanh → người khác duyệt → publish revision → theo dõi report lỗi/thu hồi. Mỗi `content_revision` và `media_asset` có provenance và giấy phép; asset chưa rõ quyền không được publish. Nội dung tham khảo từ JLPT chỉ để hiểu cấu trúc đề; không sao chép đề/audio chính thức khi chưa có quyền theo [chính sách JLPT](https://www.jlpt.jp/sp/e/policy.html).

## 5. Kiểm tra, thi thử và tiến độ

Ba cấp đánh giá: `practice` sau activity (feedback ngay, có thể làm lại), `unit_check` sau unit (đề cố định theo revision, lưu từng attempt), `mock_exam` theo level (sau P2, đề có version và thời gian, đáp án chỉ hiện sau nộp). Không gọi điểm practice là chứng chỉ. Kết quả ghi riêng theo từ/ngữ pháp/đọc/nghe; kỹ năng nói có thang đánh giá riêng. Không tự suy ra mastery của nói từ trắc nghiệm. JLPT có các phần kiến thức ngôn ngữ, đọc, nghe và không kiểm tra nói/viết: [test sections](https://www.jlpt.jp/e/guideline/testsections.html), [FAQ](https://www.jlpt.jp/e/faq/index.html). Mock exam của JaLish là luyện tập độc lập, không phải đề thi/chứng chỉ chính thức.

Khi nộp bài: server chấm theo snapshot revision đã bắt đầu, `attemptId` idempotent, đáp án không gửi trước nộp, retry không nhân điểm, lỗi mạng không báo đã lưu khi chưa có ACK. Đề có câu bị thu hồi sau khi người học bắt đầu: phiên đã nộp vẫn giữ audit, phiên chưa nộp nhận trạng thái cần tải lại và giải thích rõ; không âm thầm đổi đáp án giữa phiên. Quy tắc qua unit là ≥70% câu checkpoint và hoàn tất các activity bắt buộc; điểm đạt là tiến độ khóa học, không đồng nghĩa năng lực JLPT. Ngưỡng này cần hiệu chỉnh bằng dữ liệu pilot, không dùng để tuyên bố đỗ kỳ thi.

## 6. Voice và AI

P2 phải có **nghe**: audio người biên tập phê duyệt, transcript, điều khiển play/pause/replay/tốc độ hợp lý, tải lỗi có fallback text và trạng thái bài nghe chưa hoàn tất. Audio không tự phát. Ghi âm người học, phát lại và shadowing là P3: xin quyền microphone đúng lúc, cho phép nghe lại/xóa, có lựa chọn không lưu server. Nếu lưu server phải có consent, TTL, nút xóa, mã hóa/quyền truy cập và chính sách retention được công bố. Không chấm phát âm tự động trước khi đo sai số với giọng mục tiêu.

AI tutor P3 chỉ được dùng nội dung published làm căn cứ, nêu ID/revision nguồn trong log, trả lời bằng ngôn ngữ học phù hợp, thừa nhận khi thiếu căn cứ, có quota/chi phí và nút báo lỗi. AI có thể gợi ý lời giải hoặc tạo bài biến thể **không tính vào kiểm tra chính thức** trước khi qua kiểm chứng/human review. Không gửi email hoặc dữ liệu học cá nhân cho provider ngoài mục đích người dùng đã đồng ý. Provider/model thay được qua adapter; không chọn một hãng làm bất biến sản phẩm.

Phòng mô phỏng nói P3: người học chọn scenario, vai, ngôn ngữ đích, mức khó và thời lượng; hệ thống đưa mục tiêu giao tiếp, hội thoại bằng audio/text, transcript sau lượt nói, phản hồi theo rubric gồm phù hợp tình huống, từ vựng, ngữ pháp và mức dễ hiểu. STT sai phải cho người học sửa transcript hoặc thử lại; ngắt mạng giữ trạng thái rõ và không tính thất bại cho người học. Không ghi âm mặc định hoặc lưu vĩnh viễn. Chi phí mỗi phiên, thời gian đáp ứng, giới hạn phiên/ngày, chính sách dữ liệu và đánh giá với người học thật phải đạt gate trước khi phát hành.

## 7. Contract dữ liệu/API cần chốt trước implementation học tập

Mở rộng baseline với `programs`, `levels`, `units`, `unit_revisions`, `curriculum_objectives`, `objective_coverage`, `activities`, `activity_revisions`, `activity_assets`, `assessment_forms`, `assessment_items`, `assessment_attempts`, `skill_progress` và `content_sources`. Mọi revision xuất bản là immutable, có actor tạo/duyệt, source/license và ngày publish. `activities` dùng typed payload có schema/version riêng cho vocabulary/grammar/reading/listening; không nhét đáp án vào JSON trả cho learner. Audio liên kết với activity revision, ngôn ngữ, người cấp quyền, transcript revision và checksum. `skill_progress` khóa theo user/program/skill; số liệu gốc là attempt/event, projection có thể tính lại.

API cần bổ sung trước khi code màn tương ứng: `GET /programs`, `GET /programs/{id}/levels`, `GET /levels/{id}/units`, `GET /units/{id}`, `GET /activities/{id}`, `POST /activities/{id}/attempts`, `GET /me/skill-progress`, các endpoint CMS cho draft/review/publish unit/activity/assessment, và sau P2 mới có mock exam/recording/AI session. Tất cả endpoint phải có request/response/error, ownership, idempotency và test contract trong workstream của chúng. `GET` không bao giờ lộ đáp án. `system-spec.md` §7 hiện chỉ đủ cho lesson/MCQ cũ; không xem danh sách này là OpenAPI đã hoàn tất.

## 8. UI/UX trước khi code

Thiết kế **prototype có thể bấm** cho một hành trình P1 bằng nội dung EN/JA đại diện và trạng thái loading/empty/error/offline, transcript/audio, đúng/sai, retry. Kiểm tra với 3–5 người đúng đối tượng để phát hiện họ có hiểu hai hướng học, level, progress và unit không; ghi nhận bằng chứng, không coi cỡ mẫu này là kiểm định hiệu quả học. Chốt flow, information architecture và design tokens/component cơ bản. Tiếp đó làm một **vertical slice** chạy thật (onboarding → unit → một bài → submit → review) để kiểm tra hợp đồng dữ liệu và UI trên thiết bị. Không cần mock toàn bộ N5–N1 hoặc làm pixel-perfect mọi màn trước khi viết code. Mỗi vòng tiếp theo: intent → spec → mock → review → contract → code → test/screenshot → sửa.

## 9. Quyết định còn chờ chủ sản phẩm

1. Stack và nền tảng đã chốt: Java Spring Boot + ReactJS (TypeScript cho code mới) + PostgreSQL + Docker; web responsive/PWA trước, xem [ADR 0001](../adr/0001-stack-and-platform.md).
2. Cần chốt ngôn ngữ của tài liệu/trao đổi trong repo và copy điều hướng/tài khoản. Bài giải thích học thuật dùng EN/JA theo chiều học; không dùng tiếng Việt trong nội dung học. Quyết định copy UI phải được ghi vào ADR và cập nhật `intent.md`, UI guide, localization contract trước khi code UI.

Các mục khác trong tài liệu này là baseline có thể tiến hành thiết kế. Thay đổi phạm vi phải cập nhật `intent.md`, spec, workstream và acceptance criteria trong cùng PR.
