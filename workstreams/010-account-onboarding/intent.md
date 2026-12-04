# Workstream 010 — Account onboarding trên web

**Trạng thái:** In progress. Nối UI `/account` với profile API của 004/009; không mở khóa chương trình học mới.

## Intent và acceptance criteria

Learner đã xác minh và đăng nhập có thể tự khai báo hướng EN↔JA, trình độ riêng từng ngôn ngữ (hoặc chưa biết), timezone IANA và mục tiêu phút/ngày. UI chỉ báo đã lưu sau response thành công từ `/users/me`; khi 409 hoặc kết quả mạng chưa rõ, không tự ghi đè/retry với version cũ. Khi tải lại profile, hiện giá trị server mới nhất.

Giữ nguyên Auth contract, `null` cho level chưa biết, version/ownership/CSRF ở server và giới hạn chương trình EN←JA chưa phát hành. Không thay đổi học liệu hoặc API/schema.
