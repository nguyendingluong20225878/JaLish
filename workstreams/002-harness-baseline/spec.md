# Spec — Architecture gate

Nguồn quyết định: [ADR 0001](../../docs/adr/0001-stack-and-platform.md), [system spec §2](../../docs/spec/system-spec.md#2-context-kiến-trúc-và-công-nghệ) và [Foundation spec](../000-foundation/spec.md).

## Contract kiến trúc

| Nguồn | Dependency được phép trong lát cắt này | Dependency bị chặn |
|---|---|---|
| API | Application, Java standard library, Spring Web/HTTP, Jakarta Servlet | Domain trực tiếp, Infrastructure, Spring JDBC/SQL |
| Application | Domain, Java standard library | API, Infrastructure |
| Domain | Java standard library trừ SQL/JDBC | Spring/Jakarta framework, SQL/JDBC, API, Infrastructure |
| Infrastructure | Application, Domain, Java standard library và framework adapter | API |

Rule quét production classes trong `app.jalish`, không quét test classes. Nếu package mới xuất hiện, người thực hiện cập nhật rule theo ADR thay vì tắt gate. Test kiến trúc không thay thế kiểm nghiệp vụ.

## Readiness

`GET /health/live` vẫn trả 200 khi tiến trình sống, không hỏi DB. `GET /health/ready` vẫn trả 200 `{status:ready}` khi DB có migration thành công; trả 503 `{status:not_ready}` khi DB lỗi hoặc chưa sẵn sàng. API gọi interface Application; adapter Infrastructure thực hiện query. Response không chứa connection string/exception.

Khi PostgreSQL dừng, hai đường gọi (API trực tiếp và qua web proxy) phải trả 503/body trên trong tối đa 5 giây theo thời gian HTTP client đo được. Harness dùng timeout 45 giây để phân biệt phản hồi chậm với không phản hồi; timeout, sai status/body hoặc vượt 5 giây đều là lỗi. DB phải được khởi động lại và xác nhận healthy/ready sau phép thử, kể cả khi gate thất bại. Ngưỡng này áp dụng cho local Compose; cần đo lại trong CI/staging trước khi dùng làm SLO vận hành.

Không có migration, OpenAPI hay client DTO mới vì HTTP contract không đổi.

Quyết định ngày 01/12/2026: chủ dự án chấp nhận Hikari `connection-timeout=2000` cho local demo để đáp ứng gate 5 giây. Cấu hình hiện nằm trong `application.properties` và áp dụng cho mọi request dùng pool, gồm học/review; trước khi dùng ở môi trường ngoài local demo cần đánh giá pool contention/P95 và cấu hình timeout theo môi trường. Chấp nhận quyết định này không thay thế review diff PR #1.
