# ADR 0001 — Stack và nền tảng phát hành đầu tiên

- Ngày: 18/11/2026
- Trạng thái: Accepted theo lựa chọn của chủ sản phẩm trong hội thoại
- Phạm vi: P0 prototype, P1 pilot, P2 MVP công khai

## Bối cảnh

JaLish có curriculum, version học liệu, quyền duyệt, bài làm, lịch ôn hai chiều, tính idempotent và các ràng buộc giao dịch. Chủ sản phẩm chọn backend Java Spring Boot, frontend ReactJS, Docker; sau khi so sánh MongoDB/SQL đã chọn PostgreSQL và web responsive/PWA trước. Đặc tả cũ dùng Flutter/.NET và phát hành Android/iOS trước, cần thay thế.

## Quyết định

1. Frontend: ReactJS cho learner và CMS trên web responsive. Dùng TypeScript cho code mới để kiểm tra contract; đây là lựa chọn triển khai của đội trong phạm vi ReactJS, có thể thay nếu chủ sản phẩm yêu cầu JavaScript thuần. Một ứng dụng web với route learner/admin, phân quyền thật ở API; có manifest và service worker để hỗ trợ PWA. PWA không được gọi là app native Android/iOS.
2. Backend: Java + Spring Boot, modular monolith. Spring Web, Spring Security, Bean Validation, Spring Data JPA/Hibernate và PostgreSQL driver là hướng mặc định; OpenAPI sinh từ code, migration qua Flyway. Tách domain/application/infrastructure/API và worker bằng module/package rõ. Không để entity JPA hoặc HTTP DTO làm domain model nếu gây phụ thuộc sai.
3. Database: PostgreSQL. Bảng và transaction chịu trách nhiệm ràng buộc uniqueness, FK, version và atomicity cho nội dung, attempt và review. JSONB chỉ dùng cho payload activity có schema/version; khóa định danh, quan hệ, đáp án và event quan trọng là cột/bảng có constraint. Không thêm MongoDB trong P0–P2.
4. Docker: Compose local gồm web, API, worker, PostgreSQL, Mailpit; image và runtime version được khóa ở E0. Production dùng container cho API/worker, web static assets qua reverse proxy/CDN, managed PostgreSQL, object storage cho audio; sizing theo đo tải.
5. Offline PWA P2 chỉ cache học liệu đã xuất bản được phép lưu và app shell. Không ghi review offline trong MVP. Sau MVP mới thiết kế hàng đợi event trên IndexedDB, sync có conflict policy; service worker không được cache response có token/dữ liệu riêng tư một cách công khai.
6. Phát hành Android/iOS native chỉ xem xét bằng ADR riêng sau khi đo nhu cầu. Khả năng cài PWA tùy browser/OS; hướng dẫn sử dụng phải mô tả đúng khả năng thực tế.

## Lý do

PostgreSQL phù hợp các quan hệ và bất biến trong đặc tả hiện có, giúp dùng một transaction cho attempt/review/progress và khai báo FK/unique/index trực tiếp. Spring Boot có hỗ trợ SQL/JPA chính thức; React phục vụ web/PWA như chủ sản phẩm đã chọn. [Spring Boot SQL reference](https://docs.spring.io/spring-boot/reference/data/sql.html), [MDN PWA installability](https://developer.mozilla.org/en-US/docs/Web/Progressive_web_apps/Guides/Making_PWAs_installable).

## Tác động và việc phải cập nhật

- Thay mọi contract/hướng dẫn Flutter/.NET còn hiệu lực bằng React/Spring Boot; các repo tham khảo vẫn được nêu đúng stack gốc của chúng.
- Auth web dùng refresh token trong HttpOnly Secure SameSite cookie, access token ngắn hạn trong bộ nhớ; cấu hình CORS/CSRF và cookie phải được kiểm bằng integration/E2E test. Không lưu refresh token ở localStorage/IndexedDB.
- E0 khóa phiên bản JDK, Spring Boot, Node, PostgreSQL image, lockfiles và chọn Maven/Gradle (đề xuất Maven) trước scaffold. Không dùng `ddl-auto=update` ở production; migration có version và chạy một lần trước rollout.
- Golden tests cho FSRS được port sang Java từ bản tham chiếu đã khóa; kiểm transaction bằng PostgreSQL thật.
- Ngôn ngữ copy UI/tài liệu chưa được chốt bằng ADR này; bất biến bài học không có tiếng Việt vẫn giữ.
