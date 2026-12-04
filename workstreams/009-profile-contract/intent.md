# Workstream 009 — Profile contract

## Intent

Sửa finding PR #2: profile hiện nhận level và timezone ngoài đặc tả. Chủ sản phẩm chốt ngày 04/12/2026 rằng trình độ chưa biết dùng JSON/DB `null`.

## Acceptance criteria

- PUT `/api/v1/users/me` chỉ nhận English A2/B1/B2/C1 hoặc null; Japanese N5/N4/N3/N2/N1 hoặc null; timezone thuộc TZDB/IANA. Giá trị sai trả 400 `INVALID_PROFILE`, không tăng `version` hay ghi dữ liệu.
- PostgreSQL chặn level sai ở mọi đường ghi mới, cho phép null và không phá dữ liệu cũ khi nâng cấp. Existing invalid rows phải được báo là việc vận hành còn mở, không tự xóa/sửa.
- OpenAPI và client DTO phản ánh enum/null. Demo `knownLevel="unknown"` là contract prototype riêng và giữ nguyên.
- Test PostgreSQL thật kiểm validation, ownership, stale version, rollback và migration; CI mới trên head, review độc lập vẫn cần trước Done.
